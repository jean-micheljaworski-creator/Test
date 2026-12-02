import React, { useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './contexts/AuthContext';
import { ErrorProvider, useError } from './contexts/ErrorContext';
import { setGlobalErrorHandler, setGlobalValidationErrorHandler } from './api/apiService';
import ServiceOperationPage from './pages/ServiceOperation/ServiceOperationPage.tsx';
import ProtectedRoute from "./components/common/ProtectedRoute/ProtectedRoute";
import Layout from "./components/common/Layout/Layout.tsx";
import LoginPage from "./pages/LoginPage/LoginPage.tsx";
import MenuPage from "./pages/MenuPage/MenuPage.tsx";
import { SalespersonSelectionListPage } from './components/salesperson/SalespersonSelectionListPage';
import CustomerGroupSelectionListPage from './components/customergroup/CustomerGroupSelectionListPage';
import ZzctlZzsflDistributorSelectionSubfileScreenPage from './components/distributor/ZzctlZzsflDistributorSelectionSubfileScreenPage';
import { CustomerListScreenWorkWithCustomersPage } from './components/customer/CustomerListScreenWorkWithCustomersPage';
import { CustomerMaintenanceScreenAddChangeDeleteDisplayPage } from './components/customer/CustomerMaintenanceScreenAddChangeDeleteDisplayPage';
import Screen1CustomerIdentificationPage from './components/customerdetail/Screen1CustomerIdentificationPage';
import { Screen2BalanceSalesPage } from './components/customerdetail/Screen2BalanceSalesPage';
import { ContractListPage } from './components/contractorder/ContractListPage';
import { ContractEntryPage } from './components/contractorder/ContractEntryPage';

export const DATE_FORMAT = 'yyyy-MM-dd'

// Route configuration interface
interface RouteConfig {
  id: string;                          // Unique identifier - use original RPG program name for generated routes
  path: string;
  component: React.ComponentType;
}

// Route configurations
const routeConfigs: RouteConfig[] = [
  // Add new routes here
  {
    id: 'SERVICE_OPERATION',
    path: '/service-operation',
    component: ServiceOperationPage
  },
  {
    id: 'SLMENSEL',
    path: '/salesperson/salesperson-selection-list',
    component: SalespersonSelectionListPage
  },
  {
    id: 'CUSGRSEL',
    path: '/customer-group/customer-group-selection-list',
    component: CustomerGroupSelectionListPage
  },
  {
    id: 'DISTSSEL',
    path: '/distributor/zzctl-zzsfl-distributor-selection-subfile-screen',
    component: ZzctlZzsflDistributorSelectionSubfileScreenPage
  },
  {
    id: 'WWCUSTS',
    path: '/customer/customer-list-screen-work-with-customers',
    component: CustomerListScreenWorkWithCustomersPage
  },
  {
    id: 'WWCUSTS_MAINTENANCE',
    path: '/customer/customer-maintenance-screen-add-change-delete-display/:customerCode/:mode',
    component: CustomerMaintenanceScreenAddChangeDeleteDisplayPage
  },
  {
    id: 'CUSTMNT1',
    path: '/customer-detail/screen-1-customer-identification/:customerCode',
    component: Screen1CustomerIdentificationPage
  },
  {
    id: 'CUSTMNT1_SCREEN2',
    path: '/customer-detail/screen-2-balance-sales/:customerCode',
    component: Screen2BalanceSalesPage
  },
  {
    id: 'WWCONHDR',
    path: '/contract-order/contract-list/:customerId',
    component: ContractListPage
  },
  {
    id: 'WWCONHDR_CONTRACT_ENTRY',
    path: '/contract-order/contract-entry/:customerId/:contractId/:mode',
    component: ContractEntryPage
  },
];

// Helper function to render a route based on configuration
const renderRoute = (config: RouteConfig) => {
  const { id, path, component: Component } = config;

  const element = (
    <ProtectedRoute>
      <Layout>
        <Component />
      </Layout>
    </ProtectedRoute>
  );

  return <Route key={id} path={path} element={element} />;
};

/**
 * App content component that sets up routing and initializes error handling
 * This is separated from the main App component to use the error context
 */
const AppContent: React.FC = () => {
  const { showError, showValidationError } = useError();

  // Initialize the global error handlers for apiService
  useEffect(() => {
    setGlobalErrorHandler(showError);
    setGlobalValidationErrorHandler(showValidationError);

    // Log that global error handling is initialized
    console.log('Global error handling initialized (general + validation)');

    // Cleanup function (though not strictly necessary here)
    return () => {
      setGlobalErrorHandler(null as any);
      setGlobalValidationErrorHandler(null as any);
    };
  }, [showError, showValidationError]);

  return (
    <Router>
      <Routes>
        {/* Login route */}
        <Route path="/login" element={<LoginPage />} />

        {/* Menu route */}
        <Route path="/menu" element={
          <ProtectedRoute>
            <Layout>
              <MenuPage />
            </Layout>
          </ProtectedRoute>
        } />

        {/* Generate routes from configuration */}
        {routeConfigs.map(renderRoute)}

        {/* System routes */}
        <Route path="/" element={
          <ProtectedRoute>
            <Layout>
              <Navigate to="/menu" replace />
            </Layout>
          </ProtectedRoute>
        } />

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Router>
  );
};

/**
 * Main App component with all context providers
 * The order of providers matters: ErrorProvider should wrap everything
 * so error handling is available throughout the app
 */
const App: React.FC = () => {
  return (
    <ErrorProvider>
      <AuthProvider>
        <AppContent />
      </AuthProvider>
    </ErrorProvider>
  );
};

export default App;
