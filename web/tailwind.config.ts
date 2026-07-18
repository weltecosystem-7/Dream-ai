import type { Config } from "tailwindcss";

const config: Config = {
  content: [
    "./app/**/*.{js,ts,jsx,tsx,mdx}",
    "./components/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  darkMode: "class",
  theme: {
    extend: {
      colors: {
        space: {
          dark: "#0E0E14",
          card: "#16161E",
          border: "#232330",
        },
        cyber: {
          violet: "#8B5CF6",
          cyan: "#00E5FF",
          pink: "#FF007F",
          slate: "#94A3B8",
        }
      },
    },
  },
  plugins: [],
};
export default config;
