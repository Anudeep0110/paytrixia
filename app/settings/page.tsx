const auditRows = [
  { event: "Updated PT slab for Karnataka", user: "Admin", time: "Today, 09:10" },
  { event: "Changed default tax regime to New", user: "Finance Ops", time: "Yesterday, 18:30" },
  { event: "Added approval step for exports", user: "Admin", time: "Yesterday, 14:05" },
];

export default function SettingsPage() {
  return (
    <section className="space-y-6">
      <header className="space-y-1">
        <p className="text-sm text-muted">Settings</p>
        <h1 className="text-3xl font-semibold tracking-tight">Company and Payroll Defaults</h1>
        <p className="text-sm text-muted">
          Configure company profile, default payroll behavior, and audit visibility.
        </p>
      </header>

      <div className="grid gap-4 xl:grid-cols-2">
        <article className="card space-y-3 p-4">
          <h2 className="text-base font-semibold">Company Profile</h2>
          <label className="space-y-1 text-sm">
            <span className="text-slate-700 dark:text-slate-300">Legal Entity Name</span>
            <input
              defaultValue="Paytrixia Technologies Private Limited"
              className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
            />
          </label>
          <label className="space-y-1 text-sm">
            <span className="text-slate-700 dark:text-slate-300">Headquarter State</span>
            <select
              defaultValue="karnataka"
              className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
            >
              <option value="karnataka">Karnataka</option>
              <option value="maharashtra">Maharashtra</option>
              <option value="telangana">Telangana</option>
            </select>
          </label>
          <button
            type="button"
            className="rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white"
          >
            Save Profile
          </button>
        </article>

        <article className="card space-y-3 p-4">
          <h2 className="text-base font-semibold">Payroll Defaults</h2>
          <label className="space-y-1 text-sm">
            <span className="text-slate-700 dark:text-slate-300">Default Tax Regime</span>
            <select
              defaultValue="new"
              className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
            >
              <option value="new">New Regime</option>
              <option value="old">Old Regime</option>
            </select>
          </label>
          <label className="space-y-1 text-sm">
            <span className="text-slate-700 dark:text-slate-300">Approval Workflow</span>
            <select
              defaultValue="enabled"
              className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
            >
              <option value="enabled">Enabled</option>
              <option value="disabled">Disabled</option>
            </select>
          </label>
          <button
            type="button"
            className="rounded-lg border border-border bg-white px-4 py-2 text-sm font-medium dark:bg-slate-900 dark:text-slate-100"
          >
            Update Defaults
          </button>
        </article>
      </div>

      <article className="card p-4">
        <h2 className="text-base font-semibold">Audit Trail</h2>
        <div className="mt-4 overflow-x-auto">
          <table className="w-full min-w-[620px] text-sm">
            <thead>
              <tr className="border-b border-border text-left text-xs uppercase tracking-wide text-muted">
                <th className="px-3 py-3">Event</th>
                <th className="px-3 py-3">User</th>
                <th className="px-3 py-3">Timestamp</th>
              </tr>
            </thead>
            <tbody>
              {auditRows.map((row) => (
                <tr key={row.event} className="border-b border-slate-100 last:border-b-0 dark:border-slate-800">
                  <td className="px-3 py-3">{row.event}</td>
                  <td className="px-3 py-3">{row.user}</td>
                  <td className="px-3 py-3 text-muted">{row.time}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </article>
    </section>
  );
}
