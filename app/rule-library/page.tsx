const ruleCards = [
  {
    title: "Income Tax Slabs",
    subtitle: "Old and new regime slabs for FY 2026",
    status: "Updated 2 days ago",
  },
  {
    title: "Provident Fund (PF)",
    subtitle: "12% employee + 12% employer with wage cap controls",
    status: "Updated today",
  },
  {
    title: "Professional Tax (PT)",
    subtitle: "State-wise slabs for Karnataka, Maharashtra, Telangana",
    status: "Pending review",
  },
  {
    title: "ESI Rules",
    subtitle: "Eligibility threshold and contribution percentages",
    status: "Updated 1 week ago",
  },
];

export default function RuleLibraryPage() {
  return (
    <section className="space-y-6">
      <header className="space-y-1">
        <p className="text-sm text-muted">Rule Library</p>
        <h1 className="text-3xl font-semibold tracking-tight">Payroll Rule Definitions</h1>
        <p className="text-sm text-muted">
          Central rule source for tax, PF, PT, and formula configuration.
        </p>
      </header>

      <div className="grid gap-4 md:grid-cols-2">
        {ruleCards.map((rule) => (
          <article key={rule.title} className="card p-4">
            <h2 className="text-base font-semibold">{rule.title}</h2>
            <p className="mt-1 text-sm text-muted">{rule.subtitle}</p>
            <div className="mt-4 flex items-center justify-between">
              <span className="rounded-full bg-slate-100 px-2 py-1 text-xs text-slate-700 dark:bg-slate-800 dark:text-slate-300">
                {rule.status}
              </span>
              <button
                type="button"
                className="rounded-lg border border-border bg-white px-3 py-2 text-sm font-medium dark:bg-slate-900 dark:text-slate-100"
              >
                Edit Rule
              </button>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
