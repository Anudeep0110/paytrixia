const exportHistory = [
  {
    file: "Payroll-Summary-Apr-2026.pdf",
    type: "PDF",
    createdBy: "Finance Ops",
    createdAt: "Today, 11:32",
  },
  {
    file: "Scenario-Comparison-Q1.csv",
    type: "CSV",
    createdBy: "Founder",
    createdAt: "Today, 10:05",
  },
  {
    file: "Employee-Gross-Net-March.csv",
    type: "CSV",
    createdBy: "HR Analyst",
    createdAt: "Yesterday, 18:22",
  },
];

export default function ExportsPage() {
  return (
    <section className="space-y-6">
      <header className="space-y-1">
        <p className="text-sm text-muted">Exports</p>
        <h1 className="text-3xl font-semibold tracking-tight">Export Center</h1>
        <p className="text-sm text-muted">
          Generate payroll outputs as PDF, CSV, or shareable scenario links.
        </p>
      </header>

      <div className="grid gap-4 xl:grid-cols-[1fr_1.4fr]">
        <article className="card p-4">
          <h2 className="text-base font-semibold">Create Export</h2>
          <div className="mt-4 space-y-3">
            <label className="space-y-1 text-sm">
              <span className="text-slate-700 dark:text-slate-300">Report Type</span>
              <select
                defaultValue="monthly-summary"
                className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
              >
                <option value="monthly-summary">Monthly payroll summary</option>
                <option value="scenario-comparison">Scenario comparison</option>
                <option value="employee-breakdown">Employee breakdown</option>
              </select>
            </label>
            <label className="space-y-1 text-sm">
              <span className="text-slate-700 dark:text-slate-300">Format</span>
              <select
                defaultValue="pdf"
                className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
              >
                <option value="pdf">PDF</option>
                <option value="csv">CSV</option>
                <option value="link">Share link</option>
              </select>
            </label>
          </div>
          <button
            type="button"
            className="mt-4 rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white"
          >
            Generate Export
          </button>
        </article>

        <article className="card p-4">
          <h2 className="text-base font-semibold">Recent Exports</h2>
          <div className="mt-4 overflow-x-auto">
            <table className="w-full min-w-[540px] text-sm">
              <thead>
                <tr className="border-b border-border text-left text-xs uppercase tracking-wide text-muted">
                  <th className="px-3 py-3">File</th>
                  <th className="px-3 py-3">Type</th>
                  <th className="px-3 py-3">Created By</th>
                  <th className="px-3 py-3">Created At</th>
                </tr>
              </thead>
              <tbody>
                {exportHistory.map((item) => (
                  <tr key={item.file} className="border-b border-slate-100 last:border-b-0 dark:border-slate-800">
                    <td className="px-3 py-3 font-medium">{item.file}</td>
                    <td className="px-3 py-3">{item.type}</td>
                    <td className="px-3 py-3">{item.createdBy}</td>
                    <td className="px-3 py-3 text-muted">{item.createdAt}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </article>
      </div>
    </section>
  );
}
