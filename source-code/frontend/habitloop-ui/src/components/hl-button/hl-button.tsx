import { Component, Event, EventEmitter, Prop, h } from '@stencil/core';

@Component({
  tag: 'hl-button',
  styleUrl: 'hl-button.css',
  shadow: true,
})
export class HlButton {

  @Prop() label: string = 'Button';

  @Prop() variant: 'primary' | 'secondary' = 'primary';

  @Prop() disabled: boolean = false;

  @Event() buttonClick!: EventEmitter<void>;

  private handleClick = () => {
    if (!this.disabled) {
      this.buttonClick.emit();
    }
  };

  render() {
    return (
      <button
        class={`button ${this.variant}`}
        disabled={this.disabled}
        onClick={this.handleClick}
      >
        <slot>{this.label}</slot>
      </button>
    );
  }
}
