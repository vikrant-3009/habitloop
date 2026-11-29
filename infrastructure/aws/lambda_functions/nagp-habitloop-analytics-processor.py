import json
import os
import boto3
from botocore.exceptions import ClientError

TABLE_NAME = os.environ["TABLE_NAME"]

dynamodb = boto3.client("dynamodb")


def extract_detail(event):
    """Support single events, batched events and PutEvents envelopes."""
    if isinstance(event, list):
        return [extract_detail(item) for item in event]

    if not isinstance(event, dict):
        raise ValueError("Invalid event format")

    # Some event wrappers expose the payload under Data.
    if "Data" in event and isinstance(event["Data"], dict):
        event = event["Data"]

    detail = event.get("detail", event)

    if not isinstance(detail, dict):
        raise ValueError("Event detail must be a JSON object")

    return detail


def process_activity(detail):
    required_fields = [
        "activityLogId",
        "tenantId",
        "userId",
        "habitId",
        "actualValue",
        "activityDate"
    ]

    for field in required_fields:
        if field not in detail or detail[field] is None:
            raise ValueError(f"Missing required field: {field}")

    activity_log_id = str(detail["activityLogId"])
    tenant_id = str(detail["tenantId"])
    user_id = str(detail["userId"])
    habit_id = str(detail["habitId"])
    actual_value = detail["actualValue"]
    activity_date = str(detail["activityDate"])

    if not isinstance(actual_value, int) or isinstance(actual_value, bool) or actual_value <= 0:
        raise ValueError("actualValue must be a positive integer")

    # Validate the date format.
    from datetime import date
    date.fromisoformat(activity_date)

    # One partition per tenant and user.
    partition_key = f"TENANT#{tenant_id}#USER#{user_id}"
    sort_key = f"DATE#{activity_date}#HABIT#{habit_id}"

    try:
        dynamodb.transact_write_items(
            TransactItems=[
                {
                    "Put": {
                        "TableName": TABLE_NAME,
                        "Item": {
                            "PK": {"S": f"EVENT#{activity_log_id}"},
                            "SK": {"S": "PROCESSED"},
                            "activityLogId": {"S": activity_log_id}
                        },
                        "ConditionExpression": "attribute_not_exists(PK)"
                    }
                },
                {
                    "Update": {
                        "TableName": TABLE_NAME,
                        "Key": {
                            "PK": {"S": partition_key},
                            "SK": {"S": sort_key}
                        },
                        "UpdateExpression": (
                            "ADD totalActivityValue :value, activityCount :count"
                        ),
                        "ExpressionAttributeValues": {
                            ":value": {"N": str(actual_value)},
                            ":count": {"N": "1"}
                        }
                    }
                }
            ]
        )

        print(
            f"Analytics updated: activityLogId={activity_log_id}, "
            f"userId={user_id}, date={activity_date}"
        )

    except ClientError as error:
        error_code = error.response["Error"]["Code"]

        if error_code == "TransactionCanceledException":
            reasons = error.response.get("CancellationReasons", [])

            if reasons and reasons[0].get("Code") == "ConditionalCheckFailed":
                print(f"Duplicate event ignored: {activity_log_id}")
                return

        raise


def lambda_handler(event, context):
    print("Received analytics event:", json.dumps(event))

    details = extract_detail(event)

    if isinstance(details, list):
        for detail in details:
            process_activity(detail)
    else:
        process_activity(details)

    return {
        "statusCode": 200,
        "body": json.dumps({"message": "Analytics processed successfully"})
    }
