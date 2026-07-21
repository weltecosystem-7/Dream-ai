import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Dream AI — Elite All-in-One AI SaaS Ecosystem",
  description: "Enterprise SaaS workspace featuring specialized multi-agent grids, Figma-style visual code synthesis, comparative reasoning arenas, and 32+ design systems.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="antialiased selection:bg-violet-600/30 selection:text-violet-200">
        {children}
      </body>
    </html>
  );
}
