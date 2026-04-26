const payrollRows = [
  { label: "Gross Salary", amount: "INR 1,24,000", note: "Monthly CTC components" },
  { label: "Employee PF", amount: "INR 3,600", note: "12% of basic with cap" },
  { label: "Professional Tax", amount: "INR 200", note: "Karnataka slab" },
  { label: "TDS", amount: "INR 15,225", note: "Old regime estimate" },
  { label: "Net Salary", amount: "INR 1,04,975", note: "Payable this month" },
];

export default function ScenarioBuilderPage() {
  return (
    <section className="space-y-6">
      <header className="space-y-1">
        <p className="text-sm text-muted">Scenario Builder</p>
        <h1 className="text-3xl font-semibold tracking-tight">Build Salary Simulation</h1>
        <p className="text-sm text-muted">
          Update salary components on the left and verify the live payroll impact on
          the right.
        </p>
      </header>

      <div className="grid gap-4 xl:grid-cols-[1.5fr_1fr]">
        <form className="card space-y-4 p-4">
          <section className="space-y-3 rounded-xl border border-border p-4">
            <h2 className="text-base font-semibold">Employee Selector</h2>
            <div className="grid gap-3 sm:grid-cols-2">
              <label className="space-y-1 text-sm">
                <span className="text-slate-700 dark:text-slate-300">Employee</span>
                <input
                  defaultValue="Aarav Mehta"
                  className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
                />
              </label>
              <label className="space-y-1 text-sm">
                <span className="text-slate-700 dark:text-slate-300">Simulation Version</span>
                <input
                  defaultValue="FY26-Q1-base-v3"
                  className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
                />
              </label>
            </div>
          </section>

          <section className="space-y-3 rounded-xl border border-border p-4">
            <h2 className="text-base font-semibold">Salary Structure</h2>
            <div className="grid gap-3 sm:grid-cols-2">
              {[
                ["Basic", "52,000", "Default 42% of gross"],
                ["HRA", "26,000", "Default 50% of basic"],
                ["Special Allowance", "30,000", "Fully taxable"],
                ["Bonus", "16,000", "Monthly equivalent"],
              ].map(([label, value, hint]) => (
                <label key={label} className="space-y-1 text-sm">
                  <span className="text-slate-700 dark:text-slate-300">{label}</span>
                  <input
                    defaultValue={value}
                    className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
                  />
                  <p className="text-xs text-muted">{hint}</p>
                </label>
              ))}
            </div>
          </section>

          <section className="space-y-3 rounded-xl border border-border p-4">
            <h2 className="text-base font-semibold">Tax Settings</h2>
            <div className="grid gap-3 sm:grid-cols-2">
              <label className="space-y-1 text-sm">
                <span className="text-slate-700 dark:text-slate-300">Tax Regime</span>
                <select
                  defaultValue="old"
                  className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
                >
                  <option value="old">Old Regime</option>
                  <option value="new">New Regime</option>
                </select>
              </label>
              <label className="space-y-1 text-sm">
                <span className="text-slate-700 dark:text-slate-300">Professional Tax State</span>
                <select
                  defaultValue="karnataka"
                  className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
                >
                  <option value="karnataka">Karnataka</option>
                  <option value="maharashtra">Maharashtra</option>
                  <option value="telangana">Telangana</option>
                </select>
              </label>
              <label className="space-y-1 text-sm">
                <span className="text-slate-700 dark:text-slate-300">Metro City</span>
                <select
                  defaultValue="yes"
                  className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
                >
                  <option value="yes">Yes</option>
                  <option value="no">No</option>
                </select>
                <p className="text-xs text-muted">Affects HRA exemption threshold.</p>
              </label>
              <label className="space-y-1 text-sm">
                <span className="text-slate-700 dark:text-slate-300">80C Declaration</span>
                <input
                  defaultValue="1,50,000"
                  className="h-10 w-full rounded-lg border border-border bg-white px-3 dark:bg-slate-900 dark:text-slate-100"
                />
                <p className="text-xs text-muted">Max cap: INR 1,50,000.</p>
              </label>
            </div>
          </section>

          <div className="sticky bottom-2 flex flex-wrap items-center gap-2 rounded-xl border border-border bg-surface p-3">
            <button
              type="button"
              className="rounded-lg border border-border bg-white px-4 py-2 text-sm font-medium dark:bg-slate-900 dark:text-slate-100"
            >
              Save Draft
            </button>
            <button
              type="button"
              className="rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white"
            >
              Run Simulation
            </button>
            <button
              type="button"
              className="rounded-lg border border-border bg-white px-4 py-2 text-sm font-medium dark:bg-slate-900 dark:text-slate-100"
            >
              Compare
            </button>
            <button
              type="button"
              className="rounded-lg border border-border bg-white px-4 py-2 text-sm font-medium dark:bg-slate-900 dark:text-slate-100"
            >
              Export
            </button>
          </div>
        </form>

        <aside className="card h-fit p-4">
          <h2 className="text-base font-semibold">Live Calculation Preview</h2>
          <p className="mt-1 text-sm text-muted">
            Formulas update instantly for each salary component edit.
          </p>
          <div className="mt-4 space-y-2">
            {payrollRows.map((row) => (
              <div
                key={row.label}
                className="rounded-lg border border-border bg-slate-50 px-3 py-2 dark:bg-slate-900"
              >
                <div className="flex items-center justify-between gap-3">
                  <p className="text-sm font-medium text-foreground">{row.label}</p>
                  <p className="text-sm font-semibold text-foreground">{row.amount}</p>
                </div>
                <p className="mt-1 text-xs text-muted">{row.note}</p>
              </div>
            ))}
          </div>

          <div className="mt-4 rounded-lg border border-dashed border-border bg-white p-3 dark:bg-slate-900">
            <p className="text-xs font-medium uppercase tracking-wide text-muted">
              Formula chips
            </p>
            <div className="mt-2 flex flex-wrap gap-2 text-xs">
              <span className="rounded-full bg-blue-100 px-2 py-1 text-blue-700 dark:bg-blue-900/60 dark:text-blue-300">
                PF = 12% of Basic
              </span>
              <span className="rounded-full bg-emerald-100 px-2 py-1 text-emerald-700 dark:bg-emerald-900/60 dark:text-emerald-300">
                HRA = 50% of Basic
              </span>
              <span className="rounded-full bg-amber-100 px-2 py-1 text-amber-700 dark:bg-amber-900/60 dark:text-amber-300">
                PT as per state slab
              </span>
            </div>
          </div>
        </aside>
      </div>
    </section>
  );
}
