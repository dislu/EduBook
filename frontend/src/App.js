import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import { AuthProvider } from './contexts/AuthContext';
import Layout from './components/layout/Layout';
import ProtectedRoute from './components/common/ProtectedRoute';
import Home from './components/pages/Home';
import Login from './components/auth/Login';
import Register from './components/auth/Register';
import Dashboard from './components/pages/Dashboard';
import Courses from './components/pages/Courses';
import Tests from './components/pages/Tests';
import TakeTest from './components/pages/TakeTest';
import Profile from './components/pages/Profile';
import AdminPanel from './components/pages/AdminPanel';
import AnalyticsDashboard from './components/pages/AnalyticsDashboard';

const theme = createTheme({
  palette: {
    primary: {
      main: '#1976d2',
    },
    secondary: {
      main: '#dc004e',
    },
    background: {
      default: '#f5f5f5',
    },
  },
  typography: {
    fontFamily: '"Roboto", "Helvetica", "Arial", sans-serif',
  },
});

function App() {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <AuthProvider>
        <Router>
          <Layout>
            <Routes>
              <Route path="/" element={<Home />} />
              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />
              
              {/* Protected Routes */}
              <Route
                path="/dashboard"
                element={
                  <ProtectedRoute>
                    <Dashboard />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/profile"
                element={
                  <ProtectedRoute>
                    <div>Profile - Coming Soon</div>
                  </ProtectedRoute>
                }
              />
              <Route
                path="/courses"
                element={<Courses />}
              />
              <Route
                path="/courses/:id"
                element={<div>Course Detail - Coming Soon</div>}
              />
              <Route
                path="/tests"
                element={
                  <ProtectedRoute>
                    <Tests />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/take-test/:testId"
                element={
                  <ProtectedRoute>
                    <TakeTest />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/profile"
                element={
                  <ProtectedRoute>
                    <Profile />
                  </ProtectedRoute>
                }
              />
              
              {/* Admin Routes */}
              <Route
                path="/admin"
                element={
                  <ProtectedRoute requiredRole="ADMIN">
                    <AdminPanel />
                  </ProtectedRoute>
                }
              />
              
              <Route
                path="/analytics"
                element={
                  <ProtectedRoute requiredRole="ADMIN">
                    <AnalyticsDashboard />
                  </ProtectedRoute>
                }
              />
              
              {/* Error Routes */}
              <Route
                path="/unauthorized"
                element={
                  <div style={{ textAlign: 'center', padding: '2rem' }}>
                    <h2>Unauthorized Access</h2>
                    <p>You don't have permission to access this page.</p>
                  </div>
                }
              />
              <Route
                path="*"
                element={
                  <div style={{ textAlign: 'center', padding: '2rem' }}>
                    <h2>Page Not Found</h2>
                    <p>The page you are looking for does not exist.</p>
                  </div>
                }
              />
            </Routes>
          </Layout>
        </Router>
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;
