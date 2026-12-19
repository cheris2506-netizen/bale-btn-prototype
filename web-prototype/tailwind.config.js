/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        btn: {
          blue: '#00529B',
          logo: '#1A53E8',
          navy: '#0B2F59',
          secondary: '#2877BD',
          red: '#E53935',
          redSoft: '#FDECEC',
          light: '#EEF5FC',
          ice: '#E1EEFA',
        },
        bale: {
          bg: '#F7F9FC',
          surface: '#FFFFFF',
          border: '#E2E8F0',
          divider: '#EDF2F7',
          text: '#172B4D',
          muted: '#697586',
          success: '#218B6D',
          successSoft: '#E6F4EF',
          warning: '#E8A33E',
          warningSoft: '#FFF5E6',
          danger: '#D64545',
          dangerSoft: '#FDECEC',
        },
        tier: {
          bronze: '#A97142',
          bronzeSoft: '#FDF3EA',
          silver: '#5A6B82',
          silverSoft: '#EEF2F6',
          gold: '#C29010',
          goldSoft: '#FEF7E0',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
