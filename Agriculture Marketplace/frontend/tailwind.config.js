/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ["./src/**/*.{html,ts}"],
  theme: {
    extend: {
      colors: {
        forest: {
          DEFAULT: "#245C38",
          dark: "#1A452A",
          light: "#31774B"
        },
        leaf: {
          DEFAULT: "#78A85B",
          light: "#98C17E"
        },
        cream: {
          DEFAULT: "#F6F8F1",
          soft: "#FCFDF9"
        },
        harvest: {
          DEFAULT: "#E7B85B",
          dark: "#C9983A"
        },
        ink: {
          DEFAULT: "#25332A",
          muted: "#54665B"
        }
      },
      fontFamily: {
        sans: ['"Plus Jakarta Sans"', '"Noto Sans"', 'system-ui', 'sans-serif']
      },
      boxShadow: {
        glass: '0 8px 32px 0 rgba(36, 92, 56, 0.08)',
        spatial: '0 20px 45px -15px rgba(36, 92, 56, 0.16), 0 4px 12px -2px rgba(37, 51, 42, 0.05)'
      }
    }
  },
  plugins: []
};
