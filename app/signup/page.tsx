"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";
import AuthScene from "../_components/auth-scene";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

export default function SignupPage() {
  const router = useRouter();
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const onSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);
    setLoading(true);

    try {
      const signupResponse = await fetch(`${API_BASE_URL}/api/v1/auth/signup`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ name, email, password }),
      });

      const signupResult = (await signupResponse.json()) as { message?: string };
      if (!signupResponse.ok) {
        setError(signupResult?.message ?? "Unable to create account.");
        return;
      }

      const loginResponse = await fetch(`${API_BASE_URL}/api/v1/auth/login`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ email, password }),
      });
      const loginResult = (await loginResponse.json()) as {
        message?: string;
        data?: {
          accessToken?: string;
          user?: { name?: string; email?: string; role?: string; adminId?: string };
        };
      };

      if (!loginResponse.ok || !loginResult?.data?.accessToken) {
        setError(loginResult?.message ?? "Signup succeeded, but login failed.");
        return;
      }

      window.localStorage.setItem("paytrixia-access-token", loginResult.data.accessToken);
      if (loginResult.data.user) {
        window.localStorage.setItem("paytrixia-user", JSON.stringify(loginResult.data.user));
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
          <div className="grid md:grid-cols-[0.95fr_1.05fr]">
            <section className="p-7">
              <h1 className="text-2xl font-semibold text-white">Sign up</h1>
              <p className="mt-1 text-sm text-slate-300">
                Create your admin account in `admin_credentials`.
              </p>

              <form className="mt-5 space-y-4" onSubmit={onSubmit}>
                <label className="block space-y-1 text-sm">
                  <span className="text-slate-200">Name</span>
                  <input
                    required
                    value={name}
                    onChange={(event) => setName(event.target.value)}
                    className="h-10 w-full rounded-lg border border-white/15 bg-slate-900/70 px-3 text-slate-100"
                  />
                </label>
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
                    minLength={8}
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
                  {loading ? "Creating account..." : "Create account"}
                </button>
              </form>

              <p className="mt-4 text-sm text-slate-300">
                Already have an account?{" "}
                <Link href="/login" className="text-blue-300 underline-offset-2 hover:underline">
                  Login
                </Link>
              </p>
            </section>

            <section className="border-t border-white/10 p-7 text-white md:border-t-0 md:border-l">
              <p className="text-sm font-medium text-blue-300">Get Started</p>
              <h2 className="mt-3 text-3xl font-semibold leading-tight">
                Build your payroll simulation command center.
              </h2>
              <p className="mt-4 text-sm text-slate-300">
                Use your admin profile to configure rules, validate salary scenarios, and
                export trusted payroll outcomes for finance and HR.
              </p>
              <ul className="mt-6 space-y-3 text-sm text-slate-300">
                <li className="rounded-lg border border-white/10 bg-white/5 px-3 py-2">
                  Role-based access via `admin_credentials`
                </li>
                <li className="rounded-lg border border-white/10 bg-white/5 px-3 py-2">
                  Secure JWT login and protected dashboard routes
                </li>
                <li className="rounded-lg border border-white/10 bg-white/5 px-3 py-2">
                  Comparison-ready payroll analysis workspace
                </li>
              </ul>
            </section>
          </div>
        </div>
      </div>
    </div>
  );
}
