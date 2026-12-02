import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import ComponentTestPage from './sandbox/ComponentTestPage.tsx';
import { AuthProvider } from './contexts/AuthContext';

// Development App for component sandbox
// Includes AuthProvider so Layout.tsx can use useAuth
// Config imports are redirected to config.dev.ts via Vite aliases
const App = () => {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          <Route path="/" element={<ComponentTestPage />} />
          <Route path="*" element={<ComponentTestPage />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
};

export default App;
