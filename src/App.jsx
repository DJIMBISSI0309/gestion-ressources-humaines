import React from 'react';
import LoginPage from "./LoginPage";
import RecoverPassword from "./RecoverPassword";
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import CreateUserForm from "./CreateUserForm";
import Dashboard from "./Dashboard";
import Conges from './gestion_de_conge/Conges';
import JourFeries from './gestion_de_conge/JourFeries';
import DemandesConge from './gestion_de_conge/demandeconge';
import EmployeeList from './gestion_des_personnels/EmployeeList';
import EmployeeForm from './gestion_des_personnels/EmployeeForm';
import EmployeeLayout from './employee/EmployeeLayout';
import EmployeeDashboard from './employee/EmployeeDashboard';
import EmployeeDemandes from './employee/EmployeeDemandes';
import EmployeeConges from './employee/EmployeeConges';
import EmployeeJoursFeries from './employee/JoursFeries';
import EditProfile from './employee/EditProfile';
import CandidatList from './gestion_des_personnels/CandidatList';
import CandidatForm from './gestion_des_personnels/CandidatForm';
import EntretienList from './gestion_des_personnels/EntretienList';
import EntretienForm from './gestion_des_personnels/EntretienForm';
import EmployeeCarriere from './employee/EmployeeCarriere';
import CarriereList from './gestion_de_carriere/CarriereList';

import { isTokenValid, getStoredUser, clearSession } from './api/apiClient';

// // Protected Route component
// const ProtectedRoute = ({ children, allowedRoles }) => {
//   const [user, setUser] = useState(null);
//   const [loading, setLoading] = useState(true);

//   useEffect(() => {
//     const checkAuth = async () => {
//       const storedUser = JSON.parse(localStorage.getItem("loggedUser"));
//       if (!storedUser?._id) {
//         setLoading(false);
//         return;
//       }

//       try {
//         const response = await fetch(`http://localhost:5000/users/getuserBYID/${storedUser._id}`, {
//           credentials: "include"
//         });
        
//         if (response.ok) {
//           const userData = await response.json();
//           setUser(userData);
//         }
//       } catch (err) {
//         console.error('Auth check failed:', err);
//       }
//       setLoading(false);
//     };

//     checkAuth();
//   }, []);

//   if (loading) {
//     return <div>Loading...</div>;
//   }

//   if (!user) {
//     return <Navigate to="/" replace />;
//   }

//   if (allowedRoles && !allowedRoles.includes(user.role)) {
//     return <Navigate to={user.role === 'Employee' ? '/employee' : '/dashboard'} replace />;
//   }

//   return children;
// };

// =====================================================================
//  ProtectedRoute
//
//  Vérifie :
//    1. Présence d'un token JWT valide (non expiré)
//    2. Que le rôle de l'utilisateur figure dans allowedRoles
//
//  → Plus d'appel réseau pour vérifier la session : le JWT est
//    autosuffisant (signé par le backend, vérifié localement).
// =====================================================================
const ProtectedRoute = ({ children, allowedRoles }) => {
  // Vérification locale du token (décode le payload Base64)
  if (!isTokenValid()) {
    clearSession();
    return <Navigate to="/" replace />;
  }
  const user = getStoredUser();

  // Contrôle du rôle si des rôles autorisés sont précisés
  if (allowedRoles && !allowedRoles.includes(user?.role)) {
    // Redirection vers l'espace correspondant au rôle de l'utilisateur
    if (user?.role === 'EMPLOYE') return <Navigate to="/employee" replace />;
    return <Navigate to="/dashboard" replace />;
  }

  return children;
};

// ── Raccourci pour les routes Admin/RH ───────────────────────────────
const RH_ROLES = ['ADMINISTRATEUR', 'RESPONSABLE_RH'];


function App() {
  return (
    <Router>
      <Routes>
         {/* ── Routes publiques ─────────────────────────── */}
        <Route path="/"                 element={<LoginPage />} />
        <Route path="/recover-password" element={<RecoverPassword />} />
        
         {/* ── Dashboard RH / Admin ──────────────────────── */}
        <Route path="/dashboard" element={
          <ProtectedRoute allowedRoles={RH_ROLES}>
            <Dashboard />
          </ProtectedRoute>
        } />

         {/* ── Gestion du personnel ──────────────────────── */}
        <Route path="/employes" element={
          <ProtectedRoute allowedRoles={['RESPONSABLE_RH']}>
            <EmployeeList />
          </ProtectedRoute>
        } />

         <Route path="/employes/add" element={
          <ProtectedRoute allowedRoles={['RESPONSABLE_RH']}>
            <EmployeeForm />
          </ProtectedRoute>
        } />
        <Route path="/employes/edit/:id" element={
          <ProtectedRoute allowedRoles={['RESPONSABLE_RH']}>
            <EmployeeForm />
          </ProtectedRoute>
        } />

        {/* ── Candidats / Recrutement ───────────────────── */}
        <Route path="/candidats" element={
          <ProtectedRoute allowedRoles={RH_ROLES}>
            <CandidatList />
          </ProtectedRoute>
        } />
        <Route path="/candidats/add" element={
          <ProtectedRoute allowedRoles={['RESPONSABLE_RH']}>
            <CandidatForm />
          </ProtectedRoute>
        } />
        <Route path="/candidats/edit/:id" element={
          <ProtectedRoute allowedRoles={['RESPONSABLE_RH']}>
            <CandidatForm />
          </ProtectedRoute>
        } />
        <Route path="/entretiens" element={
          <ProtectedRoute allowedRoles={RH_ROLES}>
            <EntretienList />
          </ProtectedRoute>
        } />
        <Route path="/entretiens/:candidatId/new" element={
          <ProtectedRoute allowedRoles={['RESPONSABLE_RH']}>
            <EntretienForm />
          </ProtectedRoute>
        } />

        {/* ── Carrières ─────────────────────────────────── */}
        <Route path="/carrieres" element={
          <ProtectedRoute allowedRoles={RH_ROLES}>
            <CarriereList />
          </ProtectedRoute>
        } />

        {/* ── Congés ────────────────────────────────────── */}
        <Route path="/conges" element={
          <ProtectedRoute allowedRoles={RH_ROLES}>
            <Conges />
          </ProtectedRoute>
        } />
        <Route path="/jours-feries" element={
          <ProtectedRoute allowedRoles={RH_ROLES}>
            <JourFeries />
          </ProtectedRoute>
        } />
        <Route path="/demandes-conge" element={
          <ProtectedRoute allowedRoles={RH_ROLES}>
            <DemandesConge />
          </ProtectedRoute>
        } />

        {/* ── Espace Employé (self-service) ─────────────── */}
        <Route path="/employee" element={
          <ProtectedRoute allowedRoles={['EMPLOYE']}>
            <EmployeeLayout />
          </ProtectedRoute>
        }>
          <Route index                 element={<EmployeeDashboard />} />
          <Route path="dashboard"      element={<EmployeeDashboard />} />
          <Route path="profile"        element={<EditProfile />} />
          <Route path="demandes"       element={<EmployeeDemandes />} />
          <Route path="conges"         element={<EmployeeConges />} />
          <Route path="jours-feries"   element={<EmployeeJoursFeries />} />
          <Route path="carriere"       element={<EmployeeCarriere />} />
        </Route>

        {/* ── Fallback ──────────────────────────────────── */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Router>
  );
}

export default App;


