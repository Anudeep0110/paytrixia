"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";
import AuthScene from "../_components/auth-scene";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const onSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);
    setLoading(true);

    try {
      const response = await fetch(`${API_BASE_URL}/api/v1/auth/login`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ email, password }),
      });

      const result = (await response.json()) as {
        message?: string;
        data?: {
          accessToken?: string;
          user?: { name?: string; email?: string; role?: string; adminId?: string };
        };
      };

      if (!response.ok || !result?.data?.accessToken) {
        setError(result?.message ?? "Unable to login. Please check your credentials.");
        return;
      }

      window.localStorage.setItem("paytrixia-access-token", result.data.accessToken);
      if (result.data.user) {
        window.localStorage.setItem("paytrixia-user", JSON.stringify(result.data.user));
      }
      router.replace("/dashboard");
    } catch {
      setError("Unable to reach backend server.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="relative min-h-screen overflow-hidden">
      <AuthScene />
      <div className="absolute inset-0 bg-gradient-to-br from-slate-950/70 via-slate-900/65 to-slate-950/80" />

      <div className="relative z-10 flex min-h-screen items-center justify-center px-6 py-12">
        <div className="w-full max-w-5xl overflow-hidden rounded-2xl border border-white/15 bg-slate-900/50 shadow-2xl backdrop-blur-md">
          <div className="grid md:grid-cols-[1.05fr_0.95fr]">
            <section className="border-b border-white/10 p-7 text-white md:border-b-0 md:border-r">
              <p className="text-sm font-medium text-blue-300">Welcome Back</p>
              <h1 className="mt-3 text-3xl font-semibold leading-tight">
                Continue your payroll simulation workflow.
              </h1>
              <p className="mt-4 text-sm text-slate-300">
                Access dashboards, scenario comparisons, and export-ready payroll insights
                from one secure enterprise workspace.
              </p>
              <ul className="mt-6 space-y-3 text-sm text-slate-300">
                <li className="rounded-lg border border-white/10 bg-white/5 px-3 py-2">
                  Real-time salary and deduction previews
                </li>
                <li className="rounded-lg border border-white/10 bg-white/5 px-3 py-2">
                  Rule-aware tax and PT computation engine
                </li>
                <li className="rounded-lg border border-white/10 bg-white/5 px-3 py-2">
                  Audit trails with versioned scenario history
                </li>
              </ul>
            </section>

            <section className="p-7">
              <h2 className="text-2xl font-semibold text-white">Login</h2>
              <p className="mt-1 text-sm text-slate-300">
                Access your payroll simulation workspace.
              </p>

              <form className="mt-5 space-y-4" onSubmit={onSubmit}>
                <label className="block space-y-1 text-sm">
                  <span className="text-slate-200">Email</span>
                  <input
                    type="email"
                    required
                    value={email}
                    onChange={(event) => setEmail(event.target.value)}
                    className="h-10 w-full rounded-lg border border-white/15 bg-slate-900/70 px-3 text-slate-100"
                  />
                </label>
                <label className="block space-y-1 text-sm">
                  <span className="text-slate-200">Password</span>
                  <input
                    type="password"
                    required
                    value={password}
                    onChange={(event) => setPassword(event.target.value)}
                    className="h-10 w-full rounded-lg border border-white/15 bg-slate-900/70 px-3 text-slate-100"
                  />
                </label>

                {error ? (
                  <p className="rounded-lg border border-red-500/40 bg-red-500/10 px-3 py-2 text-sm text-red-300">
                    {error}
                  </p>
                ) : null}

                <button
                  type="submit"
                  disabled={loading}
                  className="h-10 w-full rounded-lg bg-primary text-sm font-medium text-white disabled:opacity-70"
                >
                  {loading ? "Signing in..." : "Sign in"}
                </button>
              </form>

              <p className="mt-4 text-sm text-slate-300">
                New here?{" "}
                <Link href="/signup" className="text-blue-300 underline-offset-2 hover:underline">
                  Create an account
                </Link>
              </p>
            </section>
          </div>
        </div>
      </div>
    </div>
  );
}
