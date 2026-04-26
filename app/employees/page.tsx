const employees = [
  {
    name: "Aarav Mehta",
    role: "Senior Software Engineer",
    location: "Bangalore",
    gross: "INR 1,24,000",
    status: "Complete",
  },
  {
    name: "Ishita Rao",
    role: "HR Business Partner",
    location: "Hyderabad",
    gross: "INR 92,000",
    status: "Needs regime",
  },
  {
    name: "Karthik Iyer",
    role: "Finance Analyst",
    location: "Pune",
    gross: "INR 1,08,500",
    status: "Complete",
  },
];

export default function EmployeesPage() {
  return (
    <section className="space-y-6">
      <header className="space-y-1">
        <p className="text-sm text-muted">Employees</p>
        <h1 className="text-3xl font-semibold tracking-tight">Employee Payroll Profiles</h1>
        <p className="text-sm text-muted">
          Validate salary structures and payroll-readiness before running simulations.
        </p>
      </header>

      <div className="card overflow-x-auto p-4">
        <table className="w-full min-w-[760px] text-sm">
          <thead>
            <tr className="border-b border-border text-left text-xs uppercase tracking-wide text-muted">
              <th className="px-3 py-3">Employee</th>
              <th className="px-3 py-3">Role</th>
              <th className="px-3 py-3">Location</th>
              <th className="px-3 py-3">Gross Salary</th>
              <th className="px-3 py-3">Status</th>
            </tr>
          </thead>
          <tbody>
            {employees.map((employee) => (
              <tr key={employee.name} className="border-b border-slate-100 last:border-b-0 dark:border-slate-800">
                <td className="px-3 py-3 font-medium text-foreground">{employee.name}</td>
                <td className="px-3 py-3 text-slate-700 dark:text-slate-300">{employee.role}</td>
                <td className="px-3 py-3 text-slate-700 dark:text-slate-300">{employee.location}</td>
                <td className="px-3 py-3 text-slate-700 dark:text-slate-300">{employee.gross}</td>
                <td className="px-3 py-3">
                  <span
                    className={[
                      "rounded-full px-2 py-1 text-xs font-medium",
                      employee.status === "Complete"
                        ? "bg-emerald-100 text-emerald-700 dark:bg-emerald-900/60 dark:text-emerald-300"
                        : "bg-amber-100 text-amber-700 dark:bg-amber-900/60 dark:text-amber-300",
                    ].join(" ")}
                  >
                    {employee.status}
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
