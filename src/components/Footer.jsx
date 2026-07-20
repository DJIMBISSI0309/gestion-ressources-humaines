import { Box, Typography } from "@mui/material";

const Footer = () => {
  return (
    <Box
      component="footer"
      sx={{
        mt: "auto",
        py: 2,
        px: 3,
        bgcolor: "#f5f5f5",
        borderTop: "1px solid #ddd",
        textAlign: "center",
      }}
    >
      <Typography variant="body2" color="text.secondary">
        © {new Date().getFullYear()} EcoRH - Système de Gestion des Ressources Humaines
      </Typography>

      <Typography variant="caption" color="text.secondary">
        Développé par CODECRAFTER
      </Typography>
    </Box>
  );
};

export default Footer;