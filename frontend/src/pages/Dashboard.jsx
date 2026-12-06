import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api';

export default function Dashboard() {
  const navigate = useNavigate();
  const [profile, setProfile] = useState(null);
  const [employees, setEmployees] = useState([]);
  const [disbursements, setDisbursements] = useState([]);
  const [selectedIds, setSelectedIds] = useState([]);
  const [paymentDate, setPaymentDate] = useState(new Date().toISOString().split('T')[0]);
  const [customAmount, setCustomAmount] = useState('');
  const [description, setDescription] = useState('Monthly Faculty Salary Disbursement');
  const [editingSalary, setEditingSalary] = useState({});
  const [message, setMessage] = useState(null);
  const [error, setError] = useState(null);

  const loadData = async () => {
    try {
      const meRes = await api.get('/me');
      setProfile(meRes.data);

      const disbRes = await api.get('/disbursements');
      setDisbursements(disbRes.data);

      if (meRes.data.admin) {
        const empRes = await api.get('/employees');
        setEmployees(empRes.data);
      }
    } catch (err) {
      if (err.response?.status === 401) {
        navigate('/');
      } else {
        setError(err.response?.data?.error || 'Failed to load ERP data.');
      }
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleLogout = async () => {
    await api.post('/logout');
    navigate('/');
  };

  const toggleSelect = (id) => {
    setSelectedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  };

  const toggleSelectAll = () => {
    if (selectedIds.length === employees.length) {
      setSelectedIds([]);
    } else {
      setSelectedIds(employees.map((e) => e.employeeId));
    }
  };

  const handleDisburse = async (e) => {
    e.preventDefault();
    setMessage(null);
    setError(null);

    if (selectedIds.length === 0) {
      setError('Please select at least one faculty member.');
      return;
    }

    try {
      await api.post('/disburse', {
        employeeIds: selectedIds,
        paymentDate,
        customAmount: customAmount ? parseFloat(customAmount) : null,
        description,
      });
      setMessage(`Successfully disbursed salaries to ${selectedIds.length} employee(s)!`);
      setSelectedIds([]);
      setCustomAmount('');
      loadData();
    } catch (err) {
      setError(err.response?.data?.error || 'Disbursement failed.');
    }
  };

  const handleSalaryUpdate = async (empId) => {
    setMessage(null);
    setError(null);
    const val = parseFloat(editingSalary[empId]);
    if (isNaN(val) || val < 0) {
      setError('Enter a valid non-negative salary.');
      return;
    }
    try {
      await api.put(`/employees/${empId}/salary`, { salary: val });
      setMessage('Base salary updated successfully.');
      loadData();
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to update salary.');
    }
  };

  if (error && !profile) {
    return (
      <div className="login-wrapper">
        <div className="login-card">
          <h1>Access Denied</h1>
          <p>{error}</p>
          <button className="google-btn" onClick={handleLogout}>Back to Login</button>
        </div>
      </div>
    );
  }

  if (!profile) return <div style={{ padding: '2rem' }}>Loading ERP Dashboard...</div>;

  return (
    <div>
      <nav className="navbar">
        <h2>Academic ERP — Salary Disbursement</h2>
        <div className="nav-right">
          <span>{profile.fullName}</span>
          <span className="badge">{profile.admin ? 'Accounts Admin' : profile.department}</span>
          <button className="logout-btn" onClick={handleLogout}>Logout</button>
        </div>
      </nav>

      <div className="container">
        {message && <div className="alert-success">{message}</div>}
        {error && <div className="alert-error">{error}</div>}

        {/* Employee Profile Summary */}
        <div className="card">
          <h3>My Faculty Profile</h3>
          <div className="profile-grid">
            <div className="stat-box">
              <div className="stat-label">Name</div>
              <div className="stat-value">{profile.fullName}</div>
            </div>
            <div className="stat-box">
              <div className="stat-label">Designation</div>
              <div className="stat-value">{profile.title}</div>
            </div>
            <div className="stat-box">
              <div className="stat-label">Department</div>
              <div className="stat-value">{profile.department}</div>
            </div>
            <div className="stat-box">
              <div className="stat-label">Monthly Base Salary</div>
              <div className="stat-value">₹ {profile.baseSalary?.toLocaleString('en-IN')}</div>
            </div>
          </div>
        </div>

        {/* Accounts Admin Panel: Disburse & Modify Salaries */}
        {profile.admin && (
          <div className="card">
            <h3>Accounts Department — Salary Disbursement & Payroll Management</h3>
            <form onSubmit={handleDisburse}>
              <table>
                <thead>
                  <tr>
                    <th>
                      <input
                        type="checkbox"
                        checked={employees.length > 0 && selectedIds.length === employees.length}
                        onChange={toggleSelectAll}
                      />
                    </th>
                    <th>ID</th>
                    <th>Faculty Name</th>
                    <th>Department</th>
                    <th>Title</th>
                    <th>Base Salary (₹)</th>
                    <th>Modify Base Salary</th>
                  </tr>
                </thead>
                <tbody>
                  {employees.map((emp) => (
                    <tr key={emp.employeeId}>
                      <td>
                        <input
                          type="checkbox"
                          checked={selectedIds.includes(emp.employeeId)}
                          onChange={() => toggleSelect(emp.employeeId)}
                        />
                      </td>
                      <td>{emp.employeeId}</td>
                      <td>{emp.firstName} {emp.lastName}</td>
                      <td>{emp.department?.name}</td>
                      <td>{emp.title}</td>
                      <td>₹ {emp.salary?.toLocaleString('en-IN')}</td>
                      <td style={{ display: 'flex', gap: '6px' }}>
                        <input
                          type="number"
                          placeholder="New salary"
                          style={{ width: '115px', padding: '4px 6px' }}
                          value={editingSalary[emp.employeeId] ?? ''}
                          onChange={(e) =>
                            setEditingSalary({ ...editingSalary, [emp.employeeId]: e.target.value })
                          }
                        />
                        <button
                          type="button"
                          className="btn-sm"
                          onClick={() => handleSalaryUpdate(emp.employeeId)}
                        >
                          Save
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>

              <div className="form-row">
                <div className="form-group">
                  <label>Payment Date</label>
                  <input
                    type="date"
                    value={paymentDate}
                    onChange={(e) => setPaymentDate(e.target.value)}
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Custom Amount Override (Optional)</label>
                  <input
                    type="number"
                    placeholder="Leave blank for default base salary"
                    value={customAmount}
                    onChange={(e) => setCustomAmount(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ flex: 2 }}>
                  <label>Disbursement Description</label>
                  <input
                    type="text"
                    value={description}
                    onChange={(e) => setDescription(e.target.value)}
                    required
                  />
                </div>
                <button type="submit" className="btn-primary">
                  Disburse Selected ({selectedIds.length})
                </button>
              </div>
            </form>
          </div>
        )}

        {/* Disbursement Ledger / History */}
        <div className="card">
          <h3>{profile.admin ? 'All Salary Disbursement Records' : 'My Salary History'}</h3>
          <table>
            <thead>
              <tr>
                <th>Txn ID</th>
                {profile.admin && <th>Employee</th>}
                {profile.admin && <th>Department</th>}
                <th>Payment Date</th>
                <th>Amount Disbursed (₹)</th>
                <th>Description</th>
              </tr>
            </thead>
            <tbody>
              {disbursements.length === 0 ? (
                <tr>
                  <td colSpan={profile.admin ? 6 : 4} style={{ textAlign: 'center', color: '#6b7280' }}>
                    No disbursement records found.
                  </td>
                </tr>
              ) : (
                disbursements.map((d) => (
                  <tr key={d.id}>
                    <td>#{d.id}</td>
                    {profile.admin && <td>{d.employee?.firstName} {d.employee?.lastName}</td>}
                    {profile.admin && <td>{d.employee?.department?.name}</td>}
                    <td>{d.paymentDate}</td>
                    <td><strong>₹ {d.amount?.toLocaleString('en-IN')}</strong></td>
                    <td>{d.description}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}