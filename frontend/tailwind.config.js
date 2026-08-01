/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        // Matches the Figma palette: dark slate sidebar, blue accent.
        sidebar: '#111827',
        sidebarHover: '#1f2937',
        brand: {
          DEFAULT: '#2563eb',
          dark: '#1d4ed8',
          light: '#3b82f6',
        },
      },
      boxShadow: {
        card: '0 1px 3px rgba(0,0,0,0.06), 0 1px 2px rgba(0,0,0,0.04)',
        modal: '0 20px 45px rgba(15,23,42,0.25)',
      },
    },
  },
  plugins: [],
};
