import StudentTable from './StudentTable'

export default function DynamicStudentForm({ students, onEdit, onDelete, search, onSearch, department, onDepartmentChange }) {
  return (
    <div className="dynamic-panel">
      <div className="table-toolbar">
        <input
          type="search"
          aria-label="Search students"
          placeholder="Search by name or email"
          value={search}
          onChange={(event) => onSearch(event.target.value)}
        />
        <select aria-label="Filter by department" value={department} onChange={(event) => onDepartmentChange(event.target.value)}>
          <option value="">All Departments</option>
          {['Computer Science', 'Electronics', 'Mechanical', 'Civil', 'Business'].map((item) => (
            <option key={item} value={item}>{item}</option>
          ))}
        </select>
      </div>
      <StudentTable students={students} onEdit={onEdit} onDelete={onDelete} />
    </div>
  )
}
