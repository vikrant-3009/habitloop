import { Component, h } from '@stencil/core';

@Component({
  tag: 'hl-card',
  styleUrl: 'hl-card.css',
  shadow: true,
})
export class HlCard {
  render() {
    return (
      <div class="card">
        <slot></slot>
      </div>
    );
  }
}
