"use client";

import Image from "next/image";
import Link from "next/link";
import { useEffect, useState } from "react";
import LandingHeroScene from "./_components/landing-hero-scene";
import LandingOrbitScene from "./_components/landing-orbit-scene";

export default function Home() {
  const [scrollY, setScrollY] = useState(0);

  useEffect(() => {
    const onScroll = () => setScrollY(window.scrollY);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  return (
    <div className="bg-background text-foreground">
      <header className="fixed inset-x-0 top-0 z-50 border-b border-white/10 bg-slate-950/75 backdrop-blur">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-6">
          <div className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary/20 text-sm font-semibold text-primary">
              P
            </div>
            <span className="text-sm font-semibold text-slate-100">Paytrixia</span>
          </div>
          <nav className="hidden items-center gap-6 text-sm text-slate-300 md:flex">
            <a href="#insights" className="hover:text-white">
              Insights
            </a>
            <a href="#platform" className="hover:text-white">
              Platform
            </a>
            <a href="#why-us" className="hover:text-white">
              Why us
            </a>
          </nav>
          <div className="flex items-center gap-2">
            <Link
              href="/login"
              className="rounded-lg border border-white/20 px-4 py-2 text-sm font-medium text-white"
            >
              Login
            </Link>
            <Link
              href="/signup"
              className="rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white"
            >
              Signup
            </Link>
          </div>
        </div>
      </header>

      <section className="relative min-h-screen overflow-hidden bg-slate-950 pt-16 text-white">
        <LandingHeroScene />
        <div
          aria-hidden="true"
          className="pointer-events-none absolute inset-0"
          style={{ transform: `translateY(${scrollY * 0.15}px)` }}
        >
          <div className="absolute left-[8%] top-[22%] h-48 w-48 rounded-full bg-blue-400/10 blur-2xl" />
          <div className="absolute right-[12%] top-[35%] h-56 w-56 rounded-full bg-cyan-300/10 blur-2xl" />
        </div>
        <div
          aria-hidden="true"
          className="pointer-events-none absolute inset-0"
          style={{ transform: `translateY(${-scrollY * 0.08}px)` }}
        >
          <div className="absolute left-[20%] top-[68%] h-32 w-32 rounded-full border border-white/20" />
          <div className="absolute right-[24%] top-[72%] h-20 w-20 rounded-full border border-cyan-300/35" />
        </div>
        <div
          className="relative z-10 mx-auto flex min-h-[calc(100vh-4rem)] max-w-6xl flex-col justify-center px-6"
          style={{ transform: `translateY(${scrollY * 0.1}px)` }}
        >
          <p className="text-sm font-medium text-blue-300">Enterprise Indian Payroll Platform</p>
          <h1 className="mt-4 max-w-3xl text-4xl font-semibold leading-tight tracking-tight lg:text-6xl">
            Run payroll simulations with clarity, precision, and control.
          </h1>
          <p className="mt-5 max-w-2xl text-base text-slate-300 lg:text-lg">
            Paytrixia turns complex salary components, tax rules, and compliance logic into a
            scrolling, explainable decision workflow for finance and HR teams.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link href="/signup" className="rounded-lg bg-primary px-5 py-3 text-sm font-semibold text-white">
              Start with admin signup
            </Link>
            <Link
              href="/login"
              className="rounded-lg border border-white/25 bg-white/5 px-5 py-3 text-sm font-semibold text-white"
            >
              Go to login
            </Link>
          </div>
        </div>
      </section>

      <section
        id="insights"
        className="mx-auto max-w-6xl px-6 py-20"
        style={{ transform: `translateY(${Math.max(0, (scrollY - 350) * 0.04)}px)` }}
      >
        <div className="grid gap-4 md:grid-cols-3">
          {[
            ["2.84 Cr", "Monthly payroll visibility"],
            ["428", "Active employee profiles"],
            ["97%", "Automated simulation coverage"],
          ].map(([value, label], index) => (
            <article
              key={value}
              className="card p-6"
              style={{ transform: `translateY(${Math.max(0, (scrollY - 380) * (0.03 + index * 0.015))}px)` }}
            >
              <p className="text-3xl font-semibold text-primary">{value}</p>
              <p className="mt-2 text-sm text-muted">{label}</p>
            </article>
          ))}
        </div>
      </section>

      <section id="platform" className="bg-slate-50 py-20 dark:bg-slate-950/40">
        <div className="mx-auto grid max-w-6xl gap-6 px-6 lg:grid-cols-[1.1fr_0.9fr]">
          <article className="card p-7">
            <h2 className="text-2xl font-semibold">Scrolling payroll intelligence</h2>
            <p className="mt-3 text-sm leading-6 text-muted">
              Move from inputs to insights naturally: configure components, inspect formula chips,
              compare scenarios, and export decision-grade reports without context switching.
            </p>
            <div className="mt-6 grid gap-3 sm:grid-cols-2">
              {[
                ["Scenario Builder", "Live gross/net preview"],
                ["Rule Library", "Versioned tax and PT rules"],
                ["Comparisons", "Row-wise delta visibility"],
                ["Exports", "PDF, CSV, secure links"],
              ].map(([title, subtitle]) => (
                <div key={title} className="rounded-lg border border-border bg-white p-4 dark:bg-slate-900">
                  <p className="text-sm font-semibold">{title}</p>
                  <p className="mt-1 text-xs text-muted">{subtitle}</p>
                </div>
              ))}
            </div>
          </article>

          <article
            className="card p-7"
            style={{ transform: `translateY(${Math.max(0, (scrollY - 800) * 0.08)}px)` }}
          >
            <h3 className="text-lg font-semibold">Visual components</h3>
            <div className="mt-4">
              <LandingOrbitScene />
            </div>
            <div className="mt-4 grid gap-3">
              <div className="flex items-center gap-3 rounded-lg border border-border bg-slate-50 p-3 dark:bg-slate-900">
                <Image src="/file.svg" alt="Payroll report icon" width={22} height={22} />
                <p className="text-sm text-slate-700 dark:text-slate-300">
                  Audit-friendly calculation snapshots
                </p>
              </div>
              <div className="flex items-center gap-3 rounded-lg border border-border bg-slate-50 p-3 dark:bg-slate-900">
                <Image src="/window.svg" alt="Dashboard view icon" width={22} height={22} />
                <p className="text-sm text-slate-700 dark:text-slate-300">
                  Dense yet readable financial UI blocks
                </p>
              </div>
              <div className="flex items-center gap-3 rounded-lg border border-border bg-slate-50 p-3 dark:bg-slate-900">
                <Image src="/vercel.svg" alt="Performance icon" width={22} height={22} />
                <p className="text-sm text-slate-700 dark:text-slate-300">
                  Fast interactions with scalable architecture
                </p>
              </div>
            </div>
          </article>
        </div>
      </section>

      <section id="why-us" className="mx-auto max-w-6xl px-6 py-20">
        <div className="grid gap-4 md:grid-cols-2">
          <article className="card p-6">
            <h3 className="text-xl font-semibold">Built for trust</h3>
            <p className="mt-2 text-sm text-muted">
              Every simulation includes rule snapshots, timestamps, and version history so your
              payroll decisions remain explainable.
            </p>
          </article>
          <article className="card p-6">
            <h3 className="text-xl font-semibold">Built for scale</h3>
            <p className="mt-2 text-sm text-muted">
              Start with admin credentials, onboard teams, and run comparison workflows without
              sacrificing clarity or performance.
            </p>
          </article>
        </div>
      </section>

      <section className="relative overflow-hidden bg-slate-950 py-20 text-white">
        <div
          aria-hidden="true"
          className="pointer-events-none absolute inset-0"
          style={{ transform: `translateY(${Math.max(0, (scrollY - 1800) * 0.1)}px)` }}
        >
          <div className="absolute left-[12%] top-[20%] h-36 w-36 rounded-full border border-blue-300/20" />
          <div className="absolute right-[14%] top-[35%] h-52 w-52 rounded-full border border-cyan-200/15" />
          <div className="absolute left-[50%] top-[68%] h-24 w-24 rounded-full border border-white/20" />
        </div>
        <div className="relative z-10 mx-auto max-w-6xl px-6">
          <h2 className="text-3xl font-semibold">Experience deep-scroll payroll storytelling</h2>
          <p className="mt-3 max-w-2xl text-sm text-slate-300">
            Rich 3D visuals and parallax depth are now part of the landing experience, while
            preserving enterprise clarity and conversion-focused calls to action.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link href="/signup" className="rounded-lg bg-primary px-5 py-3 text-sm font-semibold text-white">
              Create your admin account
            </Link>
            <Link
              href="/login"
              className="rounded-lg border border-white/25 bg-white/5 px-5 py-3 text-sm font-semibold text-white"
            >
              Access dashboard
            </Link>
          </div>
        </div>
      </section>

      <footer className="border-t border-border bg-surface">
        <div className="mx-auto flex max-w-6xl flex-col gap-4 px-6 py-8 text-sm text-muted md:flex-row md:items-center md:justify-between">
          <p>© {new Date().getFullYear()} Paytrixia. Indian Payroll Simulator.</p>
          <div className="flex items-center gap-4">
            <Link href="/login" className="hover:text-foreground">
              Login
            </Link>
            <Link href="/signup" className="hover:text-foreground">
              Signup
            </Link>
          </div>
        </div>
      </footer>
    </div>
  );
}
