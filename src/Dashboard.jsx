import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import {
  AppBar, Toolbar, Typography, Button, Box, Grid, Card,
  CardContent, CircularProgress, IconButton, useMediaQuery,
  CssBaseline, Avatar, useTheme, Drawer, List, ListItem,
  ListItemIcon, ListItemText, Collapse, Alert,
} from '@mui/material';
import {
  People as PeopleIcon, Assignment as DemandesIcon,
  BeachAccess as CongesIcon, Event as EventsIcon,
  Menu as MenuIcon, Logout as LogoutIcon,
  Dashboard as DashboardIcon, Work as WorkIcon,Favorite as HeartIcon,
  ExpandLess, ExpandMore, PersonAdd as PersonAddIcon,
} from '@mui/icons-material';

import apiClient, {
  getStoredUser, clearSession, photoUrl,
} from './api/apiClient';
import Footer from "./components/Footer";
// import { ThemeProvider } from "@mui/material/styles";
import Personnel from './components/Personnel';
import Conges from './components/Conges';
import JoursFeries from './components/JoursFeries';
import DemandeConge from './components/DemandeConge';
import CandidatList from './gestion_des_personnels/CandidatList';
import CandidatForm from './gestion_des_personnels/CandidatForm';
import EntretienList from './gestion_des_personnels/EntretienList';
import EntretienForm from './gestion_des_personnels/EntretienForm';
import CarriereList from './gestion_de_carriere/CarriereList';

const DRAWER_WIDTH = 240;


// ── Carte statistique ────────────────────────────────────────────────
const StatCard = ({ title, value, icon: Icon, color }) => (
  <Card sx={{
    background: color, color: 'white', height: '100%',
    transition: 'transform .3s', '&:hover': { transform: 'scale(1.02)' },
  }}>
    <CardContent>
      <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center' }}>
        <Box>
          <Typography variant="h6">{title}</Typography>
          <Typography variant="h3" fontWeight="bold">{value}</Typography>
        </Box>
        <Icon sx={{ fontSize:60, opacity:.8 }} />
      </Box>
    </CardContent>
  </Card>
);

// ── Menus ────────────────────────────────────────────────────────────
const MENU_GROUPS = [
  {
    id:'dashboard', items:[
      { text:'Tableau de bord', icon:<DashboardIcon />, key:'dashboard' },
    ],
  },
  {
    id:'personnel', title:'Gestion du Personnel', icon:<PeopleIcon />,
    roles:['RESPONSABLE_RH','ADMINISTRATEUR'],
    items:[
      { text:'Liste des employés', icon:<PeopleIcon />, key:'employees' },
    ],
  },
  {
    id:'recrutement', title:'Recrutement', icon:<PersonAddIcon />,
    roles:['RESPONSABLE_RH','ADMINISTRATEUR'],
    items:[
      { text:'Candidats',  icon:<PeopleIcon />,   key:'candidats' },
      { text:'Entretiens', icon:<DemandesIcon />,  key:'entretiens' },
    ],
  },
  {
    id:'carriere', title:'Gestion de Carrière', icon:<WorkIcon />,
    roles:['RESPONSABLE_RH','ADMINISTRATEUR'],
    items:[
      { text:'Plan de carrière', icon:<WorkIcon />, key:'carriere' },
      // { text: "Compétences", icon: <SchoolIcon />,component: "competences"},
      //  { text: "Formations", icon: <SchoolIcon />,component: "formations"}
    ],
  },
  {
    id:'conges', title:'Gestion des Congés', icon:<CongesIcon />,
    roles:['RESPONSABLE_RH','ADMINISTRATEUR'],
    items:[
      { text:'Congés',           icon:<CongesIcon />,  key:'conges' },
      { text:'Jours fériés',     icon:<EventsIcon />,  key:'joursFeries' },
      { text:'Demandes de congé',icon:<DemandesIcon />,key:'demandes' },
    ],
  },
];

const Dashboard = () => {
    const navigate  = useNavigate();
  const theme     = useTheme();
  const isMobile  = useMediaQuery('(max-width:600px)');

  const storedUser = getStoredUser();

  const [stats, setStats]           = useState({ employees:0, demandes:0, congesActifs:0, joursFeries:0 });
  const [loading, setLoading]       = useState(true);
  const [error, setError]           = useState(null);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [activeKey, setActiveKey]   = useState('dashboard');
  const [openGroups, setOpenGroups] = useState({});
  const [userPhoto, setUserPhoto]   = useState('');

  // ── Chargement photo de l'utilisateur RH (optionnel) ─────────────
  useEffect(() => {
    if (!storedUser?._id) { clearSession(); navigate('/'); return; }
    // Tenter de charger le profil pour la photo
    apiClient.get(`/employes/${storedUser._id}/profil`)
      .then(r => { if (r.data.data?.photoUrl) setUserPhoto(photoUrl(r.data.data.photoUrl)); })
      .catch(() => {});
  }, []);

  // ── Statistiques ─────────────────────────────────────────────────
  useEffect(() => {
    const fetchStats = async () => {
      setLoading(true);
      try {
        const [empRes, demandesRes, feriesRes] = await Promise.allSettled([
          apiClient.get('/rh/employes',                        { params:{ page:0, size:1 } }),
          apiClient.get('/rh/conges/demandes/en-attente',     { params:{ page:0, size:1 } }),
          apiClient.get('/rh/conges/jours-feries',            { params:{ annee: new Date().getFullYear(), page:0, size:1 } }),
        ]);

        setStats({
          employees  : empRes.status     === 'fulfilled' ? (empRes.value.data.data.totalElements    ?? 0) : 0,
          demandes   : demandesRes.status === 'fulfilled' ? (demandesRes.value.data.data.totalElements ?? 0) : 0,
          congesActifs: 0,   // valeur calculable si besoin
          joursFeries: feriesRes.status   === 'fulfilled' ? (feriesRes.value.data.data.totalElements   ?? 0) : 0,
        });
      } catch (err) {
        setError('Erreur de chargement des statistiques');
      } finally {
        setLoading(false);
      }
    };
    fetchStats();
  }, []);

  // // Gestion de la sidebar mobile
  // const handleDrawerToggle = () => {
  //   setMobileOpen(!mobileOpen);
  // };

  // // Handle menu item click
  // const handleMenuItemClick = (component) => {
  //   setActiveComponent(component);
  //   if (isMobile) {
  //     setMobileOpen(false);
  //   }
  // };

  // ── Déconnexion ───────────────────────────────────────────────────
  const handleLogout = async () => {
    try { await apiClient.post('/auth/logout'); } catch { /* ignore */ }
    clearSession();
    navigate('/');
  };

  const handleMenu = (key) => {
    setActiveKey(key);
    if (isMobile) setMobileOpen(false);
  };

  const toggleGroup = (id) =>
    setOpenGroups(p => ({ ...p, [id]: !p[id] }));

  // ── Contenu principal ─────────────────────────────────────────────
  const renderContent = () => {
    switch (activeKey) {
      case 'dashboard':
        return (
          <Box sx={{ display:'flex', justifyContent:'center' }}>
            <Grid container spacing={3} sx={{ maxWidth:1200 }}>
              <Grid item xs={12} sm={6} lg={3}>
                <StatCard title="Employés"      value={stats.employees}
                  icon={PeopleIcon}   color="linear-gradient(45deg,#2196F3,#21CBF3)" />
              </Grid>
              <Grid item xs={12} sm={6} lg={3}>
                <StatCard title="En attente"    value={stats.demandes}
                  icon={DemandesIcon} color="linear-gradient(45deg,#FF4081,#FF80AB)" />
              </Grid>
              <Grid item xs={12} sm={6} lg={3}>
                <StatCard title="Congés actifs" value={stats.congesActifs}
                  icon={CongesIcon}   color="linear-gradient(45deg,#4CAF50,#81C784)" />
              </Grid>
              <Grid item xs={12} sm={6} lg={3}>
                <StatCard title="Jours fériés"  value={stats.joursFeries}
                  icon={EventsIcon}   color="linear-gradient(45deg,#FF9800,#FFB74D)" />
              </Grid>
              {loading && (
                <Grid item xs={12} sx={{ textAlign:'center', mt:2 }}>
                  <CircularProgress />
                </Grid>
              )}
              {error && (
                <Grid item xs={12}>
                  <Alert severity="warning">{error}</Alert>
                </Grid>
              )}
            </Grid>
          </Box>
        );
      case 'employees'  : return <Personnel />;
      case 'candidats'  : return <CandidatList />;
      case 'entretiens' : return <EntretienList />;
      case 'carriere'   : return <CarriereList />;
      case 'conges'     : return <Conges />;
      case 'joursFeries': return <JoursFeries />;
      case 'demandes'   : return <DemandeConge />;
      default           : return null;
    }
  };

  // ── Drawer (sidebar) ─────────────────────────────────────────────
  const drawer = (
    <Box>
      <Toolbar sx={{
        background:'linear-gradient(45deg,#2196F3 30%,#21CBF3 90%)', color:'white',
      }}>
        <DashboardIcon sx={{ mr:1 }} />
        <Typography fontWeight="bold" fontSize="1.1rem">ECORH System</Typography>
      </Toolbar>
      <List>
        {MENU_GROUPS.map(group => {
          // Filtrer les groupes selon le rôle
          if (group.roles && !group.roles.includes(storedUser?.role)) return null;
          if (!group.title) {
            return group.items.map(item => (
              <ListItem button key={item.key} onClick={() => handleMenu(item.key)}
                sx={{ bgcolor: activeKey===item.key ? 'rgba(33,150,243,.1)' : 'transparent' }}>
                <ListItemIcon sx={{ color: activeKey===item.key ? '#2196F3' : 'inherit' }}>
                  {item.icon}
                </ListItemIcon>
                <ListItemText primary={item.text}
                  primaryTypographyProps={{ fontWeight: activeKey===item.key ? 700 : 400 }} />
              </ListItem>
            ));
          }
          return (
            <React.Fragment key={group.id}>
              <ListItem button onClick={() => toggleGroup(group.id)}>
                <ListItemIcon>{group.icon}</ListItemIcon>
                <ListItemText primary={group.title} primaryTypographyProps={{ fontWeight:500 }} />
                {openGroups[group.id] ? <ExpandLess /> : <ExpandMore />}
              </ListItem>
              <Collapse in={openGroups[group.id]} timeout="auto" unmountOnExit>
                <List disablePadding>
                  {group.items.map(item => (
                    <ListItem button key={item.key} onClick={() => handleMenu(item.key)}
                      sx={{ pl:4, bgcolor: activeKey===item.key ? 'rgba(33,150,243,.1)' : 'transparent' }}>
                      <ListItemIcon sx={{ color: activeKey===item.key ? '#2196F3' : 'inherit' }}>
                        {item.icon}
                      </ListItemIcon>
                      <ListItemText primary={item.text}
                        primaryTypographyProps={{ fontWeight: activeKey===item.key ? 700 : 400,
                          color: activeKey===item.key ? '#2196F3' : 'inherit' }} />
                    </ListItem>
                  ))}
                </List>
              </Collapse>
            </React.Fragment>
          );
        })}
      </List>
    </Box>
  );

  return (
    <Box sx={{ display:'flex' }}>
      <CssBaseline />

      {/* AppBar */}
      <AppBar position="fixed" sx={{
        width: { sm:`calc(100% - ${DRAWER_WIDTH}px)` },
        ml:    { sm:`${DRAWER_WIDTH}px` },
        bgcolor:'background.paper', color:'text.primary', boxShadow:1,
      }}>
        <Toolbar>
          <IconButton color="inherit" edge="start"
            onClick={() => setMobileOpen(!mobileOpen)}
            sx={{ mr:2, display:{ sm:'none' } }}>
            <MenuIcon />
          </IconButton>
          <Typography variant="h6" noWrap>Système de Gestion RH</Typography>
          <Box sx={{ flexGrow:1 }} />
          <Box sx={{ display:'flex', alignItems:'center', gap:2 }}>
            <Avatar src={userPhoto} sx={{ width:36, height:36, bgcolor:'#1976D2' }}>
              {storedUser?.prenom?.[0]?.toUpperCase()}
            </Avatar>
            <Typography variant="body2" sx={{ display:{ xs:'none', sm:'block' } }}>
              {storedUser?.prenom} {storedUser?.nom}
            </Typography>
            <Button color="inherit" onClick={handleLogout}
              startIcon={<LogoutIcon />} sx={{ textTransform:'none' }}>
              Déconnexion
            </Button>
          </Box>
        </Toolbar>
      </AppBar>

      {/* Sidebar */}
      <Box component="nav" sx={{ width:{ sm:DRAWER_WIDTH }, flexShrink:{ sm:0 } }}>
        <Drawer variant={isMobile ? 'temporary' : 'permanent'}
          open={mobileOpen} onClose={() => setMobileOpen(false)}
          ModalProps={{ keepMounted:true }}
          sx={{ '& .MuiDrawer-paper':{ width:DRAWER_WIDTH, boxSizing:'border-box' } }}>
          {drawer}
        </Drawer>
      </Box>

      {/* Contenu principal */}
      <Box component="main" sx={{
        flexGrow:1, 
        width:{ sm:`calc(100% - ${DRAWER_WIDTH}px)` },
        minHeight:'100vh', display:"flex",
        flexDirection:"column", bgcolor:'background.default',
      }}>
        <Toolbar />
       <Box sx={{ flexGrow:1 , p:3 }}>
        {renderContent()}
       </Box>
       {/* <Footer /> */}
       <AppBar
    component="footer"
    position="static"
    elevation={1}
    sx={{
        bgcolor: "background.paper",
        color: "text.primary",
        borderTop: "1px solid #e0e0e0",
    }}
>
    <Toolbar
        sx={{
            display: "flex",
            justifyContent: "space-between",
        }}
    >
        <Typography variant="body2">
            © {new Date().getFullYear()} ECORH — Tous droits réservés.
        </Typography>

        <Typography variant="body2">
             Version 1.0.0
        </Typography>

        <Typography variant="body2">
           Développé par CODECRAFTER <HeartIcon sx={{ fontSize:14, color:'#ef5350' }} />
        </Typography>
       
    </Toolbar>
</AppBar>

        
      </Box>
      
    </Box>
  );
};




export default Dashboard;