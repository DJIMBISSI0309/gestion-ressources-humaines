import React, { useState } from 'react';
import {
  AppBar, Toolbar, Typography, Button, Box, IconButton,
  Drawer, List, ListItem, ListItemIcon, ListItemText,
  useMediaQuery, useTheme, Avatar,
} from '@mui/material';
import {
  Menu as MenuIcon, Logout as LogoutIcon,
  Dashboard as DashboardIcon, Assignment as DemandesIcon,
  Event as JoursFeriesIcon, Person as PersonIcon, Work as WorkIcon,
  BeachAccess as CongesIcon,
} from '@mui/icons-material';
import { useNavigate, Outlet,useLocation } from 'react-router-dom';

import apiClient, { getStoredUser, clearSession, photoUrl } from '../api/apiClient';

const DRAWER_WIDTH = 240;

const MENU_ITEMS = [
  { text:'Tableau de bord', icon:<DashboardIcon />, path:'/employee/dashboard' },
  { text:'Mon Profil',      icon:<PersonIcon />,     path:'/employee/profile'   },
  { text:'Mes demandes',    icon:<DemandesIcon />,   path:'/employee/demandes'  },
  { text:'Congés',          icon:<CongesIcon />,     path:'/employee/conges'    },
  { text:'Jours fériés',    icon:<JoursFeriesIcon />,path:'/employee/jours-feries' },
  { text:'Carrière',        icon:<WorkIcon />,       path:'/employee/carriere'  },
];

const EmployeeLayout = () => {
  const [mobileOpen, setMobileOpen] = useState(false);
  const theme    = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));
  const navigate = useNavigate();
  const location = useLocation();

  const storedUser = getStoredUser();

 // ── Déconnexion JWT ────────────────────────────────────────────────
  const handleLogout = async () => {
    try {
      await apiClient.post('/auth/logout');
    } catch { /* ignore — token peut être déjà expiré */ }
    clearSession();
    navigate('/');
  };

  

  

  // ── Drawer ─────────────────────────────────────────────────────────
  const drawer = (
    <Box>
      <Toolbar sx={{
        background:'linear-gradient(45deg,#2196F3 30%,#21CBF3 90%)',
        color:'white',
      }}>
        <Box sx={{ display:'flex', alignItems:'center', gap:1, fontWeight:'bold', fontSize:'1.1rem' }}>
          <DashboardIcon /> Espace Employé
        </Box>
      </Toolbar>

      {/* Avatar employé */}
      <Box sx={{ p:2, display:'flex', alignItems:'center', gap:1.5,
        borderBottom:'1px solid', borderColor:'divider' }}>
        <Avatar sx={{ bgcolor:'#1976D2', width:40, height:40 }}>
          {storedUser?.prenom?.[0]?.toUpperCase()}
        </Avatar>
        <Box sx={{ minWidth:0 }}>
          <Typography variant="body2" fontWeight={600} noWrap>
            {storedUser?.prenom} {storedUser?.nom}
          </Typography>
          <Typography variant="caption" color="text.secondary" noWrap>
            {storedUser?.email}
          </Typography>
        </Box>
      </Box>

      <List>
        {MENU_ITEMS.map((item) => {
          const isActive = location.pathname.startsWith(item.path);
          return (
            <ListItem
              button
              key={item.text}
              onClick={() => { navigate(item.path); if (isMobile) setMobileOpen(false); }}
              sx={{
                bgcolor: isActive ? 'rgba(33,150,243,.12)' : 'transparent',
                borderLeft: isActive ? '3px solid #2196F3' : '3px solid transparent',
                '&:hover': { bgcolor:'rgba(33,150,243,.08)' },
              }}
            >
              <ListItemIcon sx={{ color: isActive ? '#2196F3' : 'text.secondary' }}>
                {item.icon}
              </ListItemIcon>
              <ListItemText
                primary={item.text}
                primaryTypographyProps={{
                  fontWeight: isActive ? 700 : 500,
                  color: isActive ? '#2196F3' : 'inherit',
                  fontSize:'0.9rem',
                }}
              />
            </ListItem>
          );
        })}
      </List>
    </Box>
  );

  return (
    <Box sx={{ display:'flex' }}>
      {/* AppBar */}
      <AppBar
        position="fixed"
        sx={{
          width: { sm:`calc(100% - ${DRAWER_WIDTH}px)` },
          ml:    { sm:`${DRAWER_WIDTH}px` },
          bgcolor:'background.paper', color:'text.primary', boxShadow:1,
        }}
      >
        <Toolbar>
          <IconButton color="inherit" edge="start"
            onClick={() => setMobileOpen(!mobileOpen)}
            sx={{ mr:2, display:{ sm:'none' } }}>
            <MenuIcon />
          </IconButton>
          <Typography variant="h6" noWrap>Espace Employé</Typography>
          <Box sx={{ flexGrow:1 }} />
          <Button
            color="inherit"
            onClick={handleLogout}
            startIcon={<LogoutIcon />}
            sx={{ textTransform:'none' }}
          >
            Déconnexion
          </Button>
        </Toolbar>
      </AppBar>

      {/* Sidebar */}
      <Box component="nav" sx={{ width:{ sm:DRAWER_WIDTH }, flexShrink:{ sm:0 } }}>
        <Drawer
          variant={isMobile ? 'temporary' : 'permanent'}
          open={mobileOpen}
          onClose={() => setMobileOpen(false)}
          ModalProps={{ keepMounted:true }}
          sx={{ '& .MuiDrawer-paper':{ width:DRAWER_WIDTH, boxSizing:'border-box' } }}
        >
          {drawer}
        </Drawer>
      </Box>

      {/* Contenu */}
      <Box component="main" sx={{
        flexGrow:1,
        width:{ sm:`calc(100% - ${DRAWER_WIDTH}px)` },
        minHeight: "100vh",display: "flex",
        flexDirection: "column",
        
        bgcolor:'background.default',
      }}>
        <Toolbar />
        
         <Box sx={{flex:1, p:2,overflow:"auto" }}>
             <Outlet />  
          </Box>
         {/* <AppBar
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
                    © {new Date().getFullYear()} ECORH System
                </Typography>
        
                <Typography variant="body2">
                     Version 1.0.0
                </Typography>
        
                <Typography variant="body2">
                   Développé par CODECRAFTER
                </Typography>
            </Toolbar>
        </AppBar> */}
      </Box>
      
    </Box>
  );
};

export default EmployeeLayout; 