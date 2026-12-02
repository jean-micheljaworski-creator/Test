import { AuthContextType } from '../contexts/AuthContextDefinition';

/**
 * Mock useAuth hook for sandbox/development mode
 * Returns fake auth data without requiring AuthProvider
 */
export const useAuth = (): AuthContextType => {
  return {
    isAuthenticated: false,
    username: 'Sandbox User',
    login: async () => {
      console.log('Login called in sandbox mode (no-op)');
      return false;
    },
    logout: () => {
      console.log('Logout called in sandbox mode (no-op)');
    },
    authHeader: () => ({}),
  };
};
