"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState } from "react";

type NavItem = {
  label: string;
  href: string;
};

const navItems: NavItem[] = [
  { label: "Dashboard", href: "/dashboard" },
  { label: "Employees", href: "/employees" },
  { label: "Scenario Builder", href: "/scenario-builder" },
  { label: "Rule Library", href: "/rule-library" },
  { label: "Comparisons", href: "/comparisons" },
  { label: "Exports", href: "/exports" },
  { label: "Settings", href: "/settings" },
];

function isActive(pathname: string, href: string): boolean {
  return pathname.startsWith(href);
}

export default function AppShell({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const [theme, setTheme] = useState<"light" | "dark">("light");
  const [userName] = useState(() => {
    if (typeof window === "undefined") {
      return "Admin";
    }
    const raw = window.localStorage.getItem("paytrixia-user");
    if (!raw) {
      return "Admin";
    }
    try {
      const parsed = JSON.parse(raw) as { name?: string };
      return parsed?.name || "Admin";
    } catch {
      return "Admin";
    }
  });
  const isPublicRoute = pathname === "/" || pathname === "/login" || pathname === "/signup";

  useEffect(() => {
    document.documentElement.setAttribute("data-theme", theme);
  }, [theme]);

  useEffect(() => {
    const token = window.localStorage.getItem("paytrixia-access-token");

    if (!isPublicRoute && !token) {
      router.replace("/login");
      return;
    }

    if ((pathname === "/login" || pathname === "/signup") && token) {
      router.replace("/dashboard");
    }
  }, [isPublicRoute, pathname, router]);

  const toggleTheme = () => {
    const nextTheme = theme === "dark" ? "light" : "dark";
    setTheme(nextTheme);
  };

  const logout = () => {
    window.localStorage.removeItem("paytrixia-access-token");
    window.localStorage.removeItem("paytrixia-user");
    router.push("/login");
  };

  if (isPublicRoute) {
    return (
      <div className="min-h-screen bg-background text-foreground">
        <main>{children}</main>
      </div>
    );
  }

  const token =
    typeof window === "undefined"
      ? null
      : window.localStorage.getItem("paytrixia-access-token");
  if (!token) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-background text-foreground">
        <p className="text-sm text-muted">Loading workspace...</p>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background text-foreground">
      <div className="mx-auto grid min-h-screen max-w-[1600px] grid-cols-1 lg:grid-cols-[250px_1fr]">
        <aside className="border-border bg-surface border-b px-4 py-6 lg:border-r lg:border-b-0 lg:px-5">
          <div className="mb-8 flex items-center gap-2 px-2">
            <div className="h-8 w-8 rounded-lg bg-primary/15 text-primary flex items-center justify-center font-bold">
              P
            </div>
            <div>
              <p className="text-sm font-semibold">Paytrixia</p>
              <p className="text-xs text-muted">Indian Payroll Simulator</p>
            </div>
          </div>

          <nav aria-label="Primary navigation" className="grid gap-1">
            {navItems.map((item) => {
              const active = isActive(pathname, item.href);

              return (
                <Link
                  key={item.href}
                  href={item.href}
                  className={[
                    "rounded-lg px-3 py-2 text-sm font-medium transition",
                    active
                      ? "bg-primary text-white"
                      : "text-slate-700 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800",
                  ].join(" ")}
                >
                  {item.label}
                </Link>
              );
            })}
          </nav>
        </aside>

        <div className="flex min-h-screen flex-col">
          <header className="border-border bg-surface border-b px-4 py-3 lg:px-8">
            <div className="flex flex-wrap items-center gap-3">
              <label htmlFor="search" className="sr-only">
                Search employees or scenarios
              </label>
              <input
                id="search"
                placeholder="Search employee, scenario, or rule..."
                className="h-10 min-w-[230px] flex-1 rounded-lg border border-border bg-white px-3 text-sm shadow-sm dark:bg-slate-900 dark:text-slate-100"
              />
              <select
                defaultValue="paytrixia-india"
                className="h-10 rounded-lg border border-border bg-white px-3 text-sm dark:bg-slate-900 dark:text-slate-100"
                aria-label="Company selector"
              >
                <option value="paytrixia-india">Paytrixia India</option>
                <option value="paytrixia-bangalore">Paytrixia Bangalore</option>
              </select>
              <button
                type="button"
                className="h-10 rounded-lg border border-border bg-white px-3 text-sm font-medium dark:bg-slate-900 dark:text-slate-100"
                onClick={toggleTheme}
                aria-label={`Switch to ${theme === "dark" ? "light" : "dark"} mode`}
                title={`Switch to ${theme === "dark" ? "light" : "dark"} mode`}
              >
                <span className="sr-only">
                  {theme === "dark" ? "Switch to light mode" : "Switch to dark mode"}
                </span>
                {theme === "dark" ? (
                  <svg
                    aria-hidden="true"
                    viewBox="0 0 24 24"
                    className="h-5 w-5"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.8"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  >
                    <circle cx="12" cy="12" r="4" />
                    <path d="M12 2v2.5M12 19.5V22M4.9 4.9l1.8 1.8M17.3 17.3l1.8 1.8M2 12h2.5M19.5 12H22M4.9 19.1l1.8-1.8M17.3 6.7l1.8-1.8" />
                  </svg>
                ) : (
                  <svg
                    aria-hidden="true"
                    viewBox="0 0 24 24"
                    className="h-5 w-5"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.8"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  >
                    <path d="M21 12.8A9 9 0 1 1 11.2 3 7 7 0 0 0 21 12.8Z" />
                  </svg>
                )}
              </button>
              <button
                type="button"
                className="h-10 rounded-lg border border-border bg-white px-3 text-sm font-medium dark:bg-slate-900 dark:text-slate-100"
                onClick={logout}
                title="Logout"
              >
                {userName}
              </button>
            </div>
          </header>

          <main className="flex-1 px-4 py-6 lg:px-8 lg:py-8">{children}</main>
        </div>
      </div>
    </div>
  );
}
