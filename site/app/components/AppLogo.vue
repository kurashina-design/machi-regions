<template>
  <!-- A hexagon (an area on the map) around a point (its representative point). -->
  <svg
    viewBox="0 0 64 64"
    aria-hidden="true"
  >
    <path
      d="M32 6 54 19v26L32 58 10 45V19Z"
      fill="none"
      stroke="var(--ui-primary)"
      stroke-width="5"
      stroke-linejoin="round"
    />
    <circle
      cx="32"
      cy="32"
      r="7"
      fill="var(--ui-primary)"
    />
  </svg>
</template>
