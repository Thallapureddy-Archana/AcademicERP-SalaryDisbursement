import React from 'react';

export default function Login() {
  const handleGoogleLogin = () => {
    window.location.href = 'http://localhost:8080/oauth2/authorization/google';
  };

  return (
    <div className="login-wrapper">
      <div className="login-card">
        <h1>Academic ERP</h1>
        <p>Faculty Salary Disbursement & Payroll Portal</p>
        <button className="google-btn" onClick={handleGoogleLogin}>
          Sign in with Google
        </button>
      </div>
    </div>
  );
}