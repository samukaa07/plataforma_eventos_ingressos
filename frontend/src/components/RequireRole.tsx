import type { ReactNode } from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import type { Papel } from '../types';

export default function RequireRole({
  role,
  children,
}: {
  role: Papel;
  children: ReactNode;
}) {
  const { user } = useAuth();

  if (!user) return <Navigate to="/login" replace />;
  if (user.papel !== role) return <Navigate to="/" replace />;

  return <>{children}</>;
}
