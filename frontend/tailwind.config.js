/** @type {import('tailwindcss').Config} */
export default {
  content: [
    './index.html',
    './src/**/*.{js,ts,jsx,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        canvas: '#f3efe6',
        ink: '#1f1f1f',
        accent: '#0b6e4f',
        coral: '#f45d48',
        cloud: '#fffaf3',
      },
      boxShadow: {
        panel: '0 10px 30px rgba(0, 0, 0, 0.08)',
      },
      fontFamily: {
        heading: ['"Space Grotesk"', 'sans-serif'],
        body: ['"Manrope"', 'sans-serif'],
      },
      keyframes: {
        riseIn: {
          '0%': { opacity: 0, transform: 'translateY(12px)' },
          '100%': { opacity: 1, transform: 'translateY(0)' },
        },
      },
      animation: {
        riseIn: 'riseIn 420ms ease-out both',
      },
    },
  },
  plugins: [],
}
