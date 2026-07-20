import React, { useState } from 'react';
import {
  Box, TextField, Button, Grid, Alert, CircularProgress, MenuItem,
} from '@mui/material';

// import { DateTimePicker } from '@mui/x-date-pickers/DateTimePicker';
// import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
// import { AdapterDateFns } from '@mui/x-date-pickers/AdapterDateFns';
// import frLocale from 'date-fns/locale/fr';
import apiClient from '../api/apiClient';

const TYPES_ENTRETIEN = [
  { value:'TECHNIQUE',         label:'Technique'         },
  { value:'RH',                label:'RH'                },
  { value:'MISE_EN_SITUATION', label:'Mise en situation' },
  { value:'PANEL',             label:'Panel'             },
  { value:'DIRECTEUR',         label:'Direction'         },
];

const INIT = {
  date         : '',
  heure        : '',
  typeEntretien: 'RH',
  lieu         : '',
  dureeMinutes : 60,
  notes        : '',
};


/**
 * Formulaire de planification d'un entretien.
 *
 * @param {string}   candidatId  - ID du candidat côté Spring Boot
 * @param {function} onSuccess   - callback après succès
 * @param {function} onCancel    - callback pour annuler
 */

const EntretienForm = ({ candidatId, onSuccess, onCancel }) => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const[form,setForm]=useState(INIT);

  // const [formData, setFormData] = useState({
  //   date_entretien: null,
  //   type_entretien: '',
  //   notes: '',
  //   statut: 'Planifié'
  // });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm(prev => ({
      ...prev,
      [name]: value
    }));
  };

  
 

  const handleSubmit = async (e) => {
    e.preventDefault();
    if(!form.date || !form.heure || !form.typeEntretien){
      setError('Date,heure et type obligatoire');
      return;
    }
    setLoading(true);
    setError(null);

    try {
       await apiClient.post(`/recrutement/candidats/${candidatId}/rendezvous`, {
        date           :form.date,
        heure          :form.heure,
        typeEntretien  :form.typeEntretien,
        notes          :form.notes || undefined,
        lieu           :form.lieu  || undefined,
        dureeMinutes   :Number(form.dureeMinutes) || 60,
       }
      );
        
       onSuccess?.();
    }catch(err){
      const msg=err.response?.data?.message;
      setError(msg || 'Erreur lors de la plannification de l\'entretien');

    }finally{
      setLoading(false);
    }

      
  };

  return (
    <Box sx={{ mt: 2 }}>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      <Box component="form"onSubmit={handleSubmit}>
        <Grid container spacing={2}>
          <Grid item xs={12} sm={6}>
            
            <TextField
              fullWidth size="small" required
              label="Date de l'entretien"
              name="date" type="date"
              InputLabelProps={{ shrink:true }}
              value={form.date}
              onChange={handleChange}
              inputProps={{ min: new Date().toISOString().split('T')[0] }}
              helperText="La date doit être dans le futur"
            />  
          </Grid>
          <Grid item xs={12} sm={6}>
             <TextField
              fullWidth size="small" required
              label="Heure"
              name="heure" type="time"
              InputLabelProps={{ shrink:true }}
              value={form.heure}
              onChange={handleChange}
            />
          </Grid>
          <Grid item xs={12} sm={6}>
          <TextField
              fullWidth size="small" required select
              label="Type d'entretien"
              name="typeEntretien"
              value={form.typeEntretien}
              onChange={handleChange}
            >
              {TYPES_ENTRETIEN.map(t => (
                <MenuItem key={t.value} value={t.value}>{t.label}</MenuItem>
              ))}
            </TextField>
          </Grid>
            {/* Durée */}
          <Grid item xs={12} sm={6}>
            <TextField
              fullWidth size="small"
              label="Durée (minutes)"
              name="dureeMinutes" type="number"
              value={form.dureeMinutes}
              onChange={handleChange}
              inputProps={{ min:15, max:480 }}
            />
          </Grid>
          {/* Lieu */}
          <Grid item xs={12}>
            <TextField
              fullWidth size="small"
              label="Lieu / Lien visioconférence"
              name="lieu"
              value={form.lieu}
              onChange={handleChange}
              placeholder="Ex : Salle A, Google Meet : https://..."
            />
          </Grid>
          {/* Notes */}
          <Grid item xs={12}>
            <TextField
              fullWidth size="small"
              label="Notes / Instructions"
              name="notes"
              value={form.notes}
              onChange={handleChange}
              multiline rows={3}
              placeholder="Informations complémentaires pour le candidat…"
            />
          </Grid>

        </Grid>

        <Box sx={{ mt: 3, display: 'flex', gap: 2, justifyContent: 'flex-end' }}>
          <Button
            variant="outlined"
            onClick={onCancel}
            disabled={loading}
          >
            Annuler
          </Button>
          <Button
            type="submit"
            variant="contained"
            disabled={loading}
          >
            {loading ? <CircularProgress size={24} /> : 'Planifier l\'entretien'}
          </Button>
        </Box>
      </Box>
    </Box>
  );
};

export default EntretienForm; 