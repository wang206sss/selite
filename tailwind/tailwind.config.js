/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    './server/src/main/resources/templates/**/*.html',
  ],
  theme: {
    extend: {
      colors: {
        primary: '#D4AF37',
        secondary: '#1A365D',
        sku: '#F5BC82',
        accent: '#3B82F6',
        neutral: {
          100: '#F5F7FA',
          200: '#E5E6EB',
          300: '#C9CDD4',
          400: '#86909C',
          500: '#4E5969',
          600: '#272E3B',
          700: '#1D2129',
          800: '#0A0C10',
        },
      },
      fontFamily: {
        inter: ['Inter', 'sans-serif'],
      },
      boxShadow: {
        'card': '0 4px 12px rgba(0, 0, 0, 0.08)',
        'card-hover': '0 8px 24px rgba(0, 0, 0, 0.12)',
        'product': '0 8px 30px rgba(0, 0, 0, 0.12)',
        'product-hover': '0 15px 40px rgba(0, 0, 0, 0.18)',
      },
    },
  },
  plugins: [],
}
