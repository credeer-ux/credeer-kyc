import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import Layout from './components/Layout';
import Dashboard from './pages/Dashboard';
import PersonRegistration from './pages/PersonRegistration';
import PersonList from './pages/PersonList';
import PersonDetails from './pages/PersonDetails';
import DocumentUpload from './pages/DocumentUpload';
import VerificationCenter from './pages/VerificationCenter';
import RealApiTesting from './pages/RealApiTesting';
import Statistics from './pages/Statistics';

function App() {
  return (
    <Router>
      <div className="min-h-screen bg-gray-50">
        <Toaster 
          position="top-right"
          toastOptions={{
            duration: 4000,
            style: {
              background: '#363636',
              color: '#fff',
            },
          }}
        />
        
        <Layout>
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/persons/new" element={<PersonRegistration />} />
            <Route path="/persons" element={<PersonList />} />
            <Route path="/persons/:id" element={<PersonDetails />} />
            <Route path="/documents" element={<DocumentUpload />} />
            <Route path="/verification" element={<VerificationCenter />} />
            <Route path="/api-testing" element={<RealApiTesting />} />
            <Route path="/statistics" element={<Statistics />} />
          </Routes>
        </Layout>
      </div>
    </Router>
  );
}

export default App;