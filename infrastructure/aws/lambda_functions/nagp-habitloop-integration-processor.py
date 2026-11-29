import json
import os
import urllib.request
import urllib.error

ACTIVITY_SERVICE_URL = os.environ["ACTIVITY_SERVICE_URL"].rstrip("/")
INTERNAL_SERVICE_TOKEN = os.environ["INTERNAL_SERVICE_TOKEN"]


def extract_details(event):
    """Handle both single events and list-based subscriber payloads."""

    if isinstance(event, list):
        details = []
        for item in event:
            details.extend(extract_details(item))
        return details

    if not isinstance(event, dict):
        raise ValueError("Invalid event format")

    # Support the new subscriber's Data wrapper.
    if "Data" in event:
        data = event["Data"]

        if isinstance(data, str):
            data = json.loads(data)

        if isinstance(data, dict):
            event = data

    detail = event.get("detail", event)

    if not isinstance(detail, dict):
        raise ValueError("Event detail must be a JSON object")

    return [detail]


def process_integration_event(detail):
    required_fields = [
        "tenantId",
        "userId",
        "habitId",
        "actualValue",
        "activityDate"
    ]

    for field in required_fields:
        if field not in detail or detail[field] is None:
            raise ValueError(f"Missing required field: {field}")

    actual_value = detail["actualValue"]

    if (
        not isinstance(actual_value, int)
        or isinstance(actual_value, bool)
        or actual_value <= 0
    ):
        raise ValueError("actualValue must be a positive integer")

    payload = {
        "tenantId": detail["tenantId"],
        "userId": detail["userId"],
        "habitId": detail["habitId"],
        "actualValue": actual_value,
        "activityDate": detail["activityDate"]
    }

    request_data = json.dumps(payload).encode("utf-8")

    request = urllib.request.Request(
        url=f"{ACTIVITY_SERVICE_URL}/internal/activity-logs",
        data=request_data,
        headers={
            "Content-Type": "application/json",
            "X-Internal-Service-Token": INTERNAL_SERVICE_TOKEN
        },
        method="POST"
    )

    with urllib.request.urlopen(request, timeout=15) as response:
        response_body = response.read().decode("utf-8")

        print("Activity Service response status:", response.status)
        print("Activity Service response:", response_body)


def lambda_handler(event, context):
    print("Received EventBridge event:", json.dumps(event))

    try:
        details = extract_details(event)

        for detail in details:
            process_integration_event(detail)

        return {
            "statusCode": 200,
            "body": json.dumps({
                "message": "Integration events processed successfully",
                "processedCount": len(details)
            })
        }

    except urllib.error.HTTPError as error:
        error_body = error.read().decode("utf-8", errors="replace")
        print("Activity Service HTTP error:", error.code, error_body)
        raise

    except urllib.error.URLError as error:
        print("Could not connect to Activity Service:", str(error))
        raise

    except Exception as error:
        print("Integration event processing failed:", str(error))
        raise
