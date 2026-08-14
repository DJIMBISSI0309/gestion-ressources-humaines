import React, { useState } from "react";
import { useNavigate,Link  } from "react-router-dom";

import {
  Box,Grid, Container, Paper, TextField, Button, Typography,
  Checkbox, FormControlLabel, Alert, CircularProgress,
  InputAdornment, IconButton,
} from '@mui/material';
import {
  Email as EmailIcon, Lock as LockIcon,
  Visibility as VisibilityIcon, VisibilityOff as VisibilityOffIcon,
} from '@mui/icons-material';

import apiClient, { saveSession } from './api/apiClient';
import loginImage from "./assets/connexion.jpg";

const LoginPage = () => {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [remember, setRemember] = useState(false);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    try {
     
      // -------------------- Appel backend Spring Boot ----------------------------------------
      const response = await apiClient.post('/auth/login', { email, password });

      // La réponse est enveloppée dans ApiResponse<AuthResponse>
      
      const { success, data, message } = response.data;

     

       if (!success || !data?.userId) {
        throw new Error(message || 'Réponse invalide du serveur');
      }

      // console.log(response.data); // <-- AJOUTE CE LOG

       //-------- Sauvegarde token + infos utilisateur ---------------------------
      saveSession(data);

      // ----------------------- Redirection selon le rôle ---------------------------------------
      //  ADMINISTRATEUR / RESPONSABLE_RH → tableau de bord RH
      //  EMPLOYE → espace employé
      switch (data.role) {
        case 'EMPLOYE':
          navigate('/employee');
          break;
        case 'ADMINISTRATEUR':
        case 'RESPONSABLE_RH':
        default:
          navigate('/dashboard');
      }
    } catch (err) {
      // Axios encapsule l'erreur HTTP dans err.response
      const backendMsg = err.response?.data?.message;
      setError(backendMsg || err.message || 'Impossible de se connecter. Vérifiez vos identifiants.');
    } finally {
      setLoading(false);
    }
  };
      
  

  return (
    <Grid container >
      {/* Partie Image */}
      <Grid
        size={{ xs: 12, md: 6 }}
        sx={{
          display: { xs: "none", md: "block" }
        }}
      >
        <Box
          component="img"
          src={loginImage}
          alt="Connexion"
          sx={{
            width: "100%",
            height: "100%",
            objectFit: "cover"
          }}
        />
      </Grid>
    
      {/* Partie Formulaire */}
      <Grid
        size={{ xs: 12, md: 6 }}
        sx={{
          display: "flex",
          justifyContent: "center",
          alignItems: "center",
          bgcolor: "#f5f5f5"
        }}
      >
        <Paper
          elevation={6}
          sx={{
            width: 420,
            p: 3,
            borderRadius: 3
          }}
        >
          <Typography
            component="h1"
            variant="h4"
            sx={{
              mb: 3,
              fontWeight: 'bold',
              color: '#1976D2',
              textAlign: 'center'
            }}
          >
            ECORH System
          </Typography>

          <Typography
            variant="h6"
            sx={{
              mb: 4,
              color: 'text.secondary',
              textAlign: 'center'
            }}
          >
            Connectez-vous à votre compte
          </Typography>

          <Box component="form" onSubmit={handleLogin} sx={{ width: '100%' }}>
            <TextField
              fullWidth
              label="Adresse email"
              variant="outlined"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required type="email"
              sx={{ mb: 2 }}
              autoComplete="email"
              InputProps={{
                startAdornment: (
                  <InputAdornment position="start">
                    <EmailIcon color="primary" />
                  </InputAdornment>
                ),
              }}
            />

          
            {/* ── Mot de passe ── */}
            <TextField
              fullWidth label="Mot de passe"
              type={showPassword ? 'text' : 'password'}
              variant="outlined" value={password}
              onChange={(e) => setPassword(e.target.value)}
              required autoComplete="current-password" sx={{ mb: 2 }}
              InputProps={{
                startAdornment: (
                  <InputAdornment position="start"><LockIcon color="primary" /></InputAdornment>
                ),
                endAdornment: (
                  <InputAdornment position="end">
                    <IconButton onClick={() => setShowPassword(!showPassword)} edge="end">
                      {showPassword ? <VisibilityOffIcon /> : <VisibilityIcon />}
                    </IconButton>
                  </InputAdornment>
                ),
              }}
            />

          {/* ── Se souvenir / Mot de passe oublié ── */}
            <Box sx={{ 
              display: 'flex', 
              justifyContent: 'space-between', 
              alignItems: 'center',
              mb: 3 
            }}>
              <FormControlLabel
                control={
                  <Checkbox
                    checked={remember}
                    onChange={(e) => setRemember(e.target.checked)}
                    color="primary"
                  />
                }
                label="Se souvenir de moi"
              />
              <Link 
                to="/recover-password"
                style={{
                  color: '#1976D2',
                  textDecoration: 'none',
                  '&:hover': {
                    textDecoration: 'underline'
                  }
                }}
              >
                Mot de passe oublié ?
              </Link>
            </Box>
              {/* ── Message d'erreur ── */}
            {error && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {error}
              </Alert>
            )}
            {/* ── Bouton connexion ── */}
            <Button
              type="submit"
              fullWidth
              variant="contained"
              size="large"
              disabled={loading}
              sx={{
                py: 1.5,
                mb: 2,
                background: 'linear-gradient(45deg, #2196F3 30%, #1976D2 90%)',
                '&:hover': {
                  background: 'linear-gradient(45deg, #1976D2 30%, #1565C0 90%)',
                }
              }}
            >
              {loading ? (
                <CircularProgress size={24} color="inherit" />
              ) : (
                'Se connecter'
              )}
            </Button>

            <Typography
              variant="body2"
              color="text.secondary"
              align="center"
              sx={{ mt: 2 }}
            >
              &copy; {new Date().getFullYear()} ECORH System - Tous droits réservés
            </Typography>
          </Box>
        </Paper>
      </Grid>
    {/* </Box> */}
    </Grid>
  );
};

export default LoginPage;
