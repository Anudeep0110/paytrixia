export default function DashboardPage() {
  const metrics = [
    { label: "Total Monthly Payroll", value: "INR 2.84 Cr", trend: "+4.1% MoM" },
    { label: "Gross Cost", value: "INR 3.06 Cr", trend: "+3.2% MoM" },
    { label: "Total Deductions", value: "INR 42.7 L", trend: "-1.1% MoM" },
    { label: "Active Employees", value: "428", trend: "+18 this month" },
  ];

  const trendRows = [
    { month: "Jan", payroll: 2.56, delta: "+1.8%" },
    { month: "Feb", payroll: 2.63, delta: "+2.7%" },
    { month: "Mar", payroll: 2.72, delta: "+3.4%" },
    { month: "Apr", payroll: 2.84, delta: "+4.1%" },
  ];

  const alerts = [
    {
      title: "PF threshold breach",
      detail: "6 employees exceeded contribution cap this cycle.",
      level: "warning",
    },
    {
      title: "Missing tax regime",
      detail: "3 profiles require old/new regime selection.",
      level: "error",
    },
    {
      title: "PT state mismatch",
      detail: "Karnataka and Maharashtra slabs changed this week.",
      level: "info",
    },
  ];

  const recentScenarios = [
    {
      name: "FY 26 Q1 Hiring Plan",
      owner: "Finance Ops",
      updated: "14 min ago",
      status: "Completed",
    },
    {
      name: "Bangalore Sales Team Reband",
      owner: "HR Analyst",
      updated: "1 hour ago",
      status: "Draft",
    },
    {
      name: "Annual Bonus Sensitivity",
      owner: "Founder",
      updated: "Today, 10:24",
      status: "Completed",
    },
  ];

  const shortcuts = [
    "Create new simulation profile",
    "Import salary revisions (CSV)",
    "Open current payroll audit trail",
    "Export latest monthly summary",
  ];

  return (
    <section className="space-y-6">
      <header className="space-y-1">
        <p className="text-sm text-muted">Dashboard</p>
        <h1 className="text-3xl font-semibold tracking-tight text-foreground">
          Payroll Overview
        </h1>
        <p className="text-sm text-muted">
          Live snapshot of payroll status, risk alerts, and recent simulations.
        </p>
      </header>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {metrics.map((metric) => (
          <article key={metric.label} className="card p-4">
            <p className="text-sm text-muted">{metric.label}</p>
            <p className="mt-2 text-2xl font-semibold text-foreground">
              {metric.value}
            </p>
            <p className="mt-1 text-xs text-secondary">{metric.trend}</p>
          </article>
        ))}
      </div>

      <div className="grid gap-4 xl:grid-cols-[2fr_1fr]">
        <article className="card p-4">
          <h2 className="text-base font-semibold">Scenario Trend</h2>
          <p className="mt-1 text-sm text-muted">
            Monthly payroll movement with cost delta signals.
          </p>
          <div className="mt-4 space-y-3">
            {trendRows.map((row) => (
              <div key={row.month} className="grid grid-cols-[56px_1fr_74px] items-center gap-3">
                <p className="text-sm text-slate-700 dark:text-slate-300">{row.month}</p>
                <div className="h-2 rounded-full bg-slate-100 dark:bg-slate-800">
                  <div
                    className="h-2 rounded-full bg-primary"
                    style={{ width: `${(row.payroll / 3.2) * 100}%` }}
                  />
                </div>
                <p className="text-right text-xs font-medium text-secondary">
                  {row.delta}
                </p>
              </div>
            ))}
          </div>
        </article>

        <article className="card p-4">
          <h2 className="text-base font-semibold">Attention Alerts</h2>
          <ul className="mt-4 space-y-3">
            {alerts.map((alert) => (
              <li
                key={alert.title}
                className="rounded-lg border border-border bg-slate-50 p-3 dark:bg-slate-900"
              >
                <p className="text-sm font-medium text-foreground">{alert.title}</p>
                <p className="mt-1 text-xs text-muted">{alert.detail}</p>
                <p
                  className={[
                    "mt-2 inline-flex rounded-full px-2 py-1 text-[11px] font-medium",
                    alert.level === "error"
                      ? "bg-red-100 text-red-700"
                      : alert.level === "warning"
                        ? "bg-amber-100 text-amber-700"
                        : "bg-blue-100 text-blue-700",
                  ].join(" ")}
                >
                  {alert.level}
                </p>
              </li>
            ))}
          </ul>
        </article>
      </div>

      <div className="grid gap-4 xl:grid-cols-[2fr_1fr]">
        <article className="card p-4">
          <h2 className="text-base font-semibold">Recent Simulations</h2>
          <div className="mt-4 overflow-x-auto">
            <table className="w-full min-w-[520px] border-separate border-spacing-y-2 text-sm">
              <thead>
                <tr className="text-left text-xs uppercase tracking-wide text-muted">
                  <th className="pb-2">Scenario</th>
                  <th className="pb-2">Owner</th>
                  <th className="pb-2">Updated</th>
                  <th className="pb-2">Status</th>
                </tr>
              </thead>
              <tbody>
                {recentScenarios.map((scenario) => (
                  <tr key={scenario.name} className="rounded-lg bg-slate-50 dark:bg-slate-900">
                    <td className="rounded-l-lg px-3 py-2 font-medium text-foreground">
                      {scenario.name}
                    </td>
                    <td className="px-3 py-2 text-slate-700 dark:text-slate-300">
                      {scenario.owner}
                    </td>
                    <td className="px-3 py-2 text-muted">{scenario.updated}</td>
                    <td className="rounded-r-lg px-3 py-2">
                      <span className="rounded-full bg-emerald-100 px-2 py-1 text-xs font-medium text-emerald-700 dark:bg-emerald-900/60 dark:text-emerald-300">
                        {scenario.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </article>

        <article className="card p-4">
          <h2 className="text-base font-semibold">Quick Shortcuts</h2>
          <ul className="mt-4 space-y-2 text-sm">
            {shortcuts.map((item) => (
              <li key={item}>
                <button
                  type="button"
                  className="w-full rounded-lg border border-border bg-white px-3 py-2 text-left text-slate-700 transition hover:bg-slate-50 dark:bg-slate-900 dark:text-slate-300 dark:hover:bg-slate-800"
                >
                  {item}
                </button>
              </li>
            ))}
          </ul>
        </article>
      </div>
    </section>
  );
}
