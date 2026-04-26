const rows = [
  { item: "Basic", a: "30,000", b: "33,000", delta: "+10.0%", change: "up" },
  { item: "HRA", a: "15,000", b: "16,500", delta: "+10.0%", change: "up" },
  { item: "Special Allowance", a: "20,000", b: "24,000", delta: "+20.0%", change: "up" },
  { item: "PF", a: "3,600", b: "3,960", delta: "+360", change: "up" },
  { item: "TDS", a: "11,850", b: "13,600", delta: "+1,750", change: "up" },
  { item: "Net Pay", a: "40,975", b: "43,120", delta: "+2,145", change: "up" },
];

export default function ComparisonsPage() {
  return (
    <section className="space-y-6">
      <header className="space-y-1">
        <p className="text-sm text-muted">Comparisons</p>
        <h1 className="text-3xl font-semibold tracking-tight">Scenario Difference View</h1>
        <p className="text-sm text-muted">
          Side-by-side payroll comparison with clear deltas for each salary component.
        </p>
      </header>

      <div className="card flex flex-wrap items-center justify-between gap-3 p-4">
        <div>
          <p className="text-sm text-muted">Summary delta (monthly)</p>
          <p className="text-xl font-semibold text-secondary">+ INR 2,145</p>
        </div>
        <div>
          <p className="text-sm text-muted">Summary delta (annual)</p>
          <p className="text-xl font-semibold text-secondary">+ INR 25,740</p>
        </div>
        <div className="flex gap-2">
          <button
            type="button"
            className="rounded-lg border border-border bg-white px-4 py-2 text-sm font-medium dark:bg-slate-900 dark:text-slate-100"
          >
            Swap Scenarios
          </button>
          <button
            type="button"
            className="rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white"
          >
            Export Diff
          </button>
        </div>
      </div>

      <div className="card overflow-x-auto p-4">
        <table className="w-full min-w-[760px] text-sm">
          <thead>
            <tr className="border-b border-border text-left text-xs uppercase tracking-wide text-muted">
              <th className="px-3 py-3">Item</th>
              <th className="px-3 py-3">Scenario A</th>
              <th className="px-3 py-3">Scenario B</th>
              <th className="px-3 py-3">Delta</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((row) => (
              <tr key={row.item} className="border-b border-slate-100 last:border-b-0 dark:border-slate-800">
                <td className="px-3 py-3 font-medium">{row.item}</td>
                <td className="px-3 py-3">{row.a}</td>
                <td className="px-3 py-3 bg-emerald-50 dark:bg-emerald-900/20">{row.b}</td>
                <td className="px-3 py-3">
                  <span
                    className={[
                      "rounded-full px-2 py-1 text-xs font-medium",
                      row.change === "up"
                        ? "bg-emerald-100 text-emerald-700 dark:bg-emerald-900/60 dark:text-emerald-300"
                        : "bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300",
                    ].join(" ")}
                  >
                    {row.delta}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
