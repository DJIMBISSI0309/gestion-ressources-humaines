import React from 'react';
import { Document, Page, Text, View, StyleSheet } from '@react-pdf/renderer';

const TYPE_LABELS = {
  ANNUEL:'Congé annuel', MALADIE:'Maladie', MATERNITE:'Maternité',
  PATERNITE:'Paternité', SANS_SOLDE:'Sans solde',
  EXCEPTIONNEL:'Exceptionnel', RECUPERATION:'Récupération',
};

const fmtDate = (d) => {
  if (!d) return '—';
  try { return new Date(d).toLocaleDateString('fr-FR'); }
  catch { return d; }
};


const styles = StyleSheet.create({
  page: {
    flexDirection:'column', backgroundColor:'#ffffff',
    padding:40, position:'relative',
  },
  watermark: {
    position:'absolute', top:'45%', left:'20%',
    fontSize:70, color:'rgba(76,175,80,0.12)',
    transform:'rotate(-45deg)', fontWeight:'bold',
  },
  header: { marginBottom:30, textAlign:'center' },
  title: { fontSize:22, marginBottom:8, color:'#2196F3' },
  subtitle: { fontSize:14, color:'#666', marginBottom:5 },
  line: { fontSize:11, color:'#444', marginBottom:4,
    borderBottom:'0.5pt solid #eee', paddingBottom:4 },
  section: { margin:10, padding:10 },
  label: { fontWeight:'bold', color:'#333' },
  footer: {
    position:'absolute', bottom:30, left:40, right:40,
    textAlign:'center', color:'#888', fontSize:9,
    borderTop:'0.5pt solid #eee', paddingTop:8,
  },
  badge: {
    backgroundColor:'#E8F5E9', padding:'4 12', borderRadius:4,
    color:'#388E3C', fontSize:12, alignSelf:'flex-start', marginTop:8,
  },
});


const Row = ({ label, value }) => (
  <Text style={styles.line}>
    <Text style={styles.label}>{label} : </Text>{value}
  </Text>
);

const CongePDF = ({ conge, employee }) => (
  <Document>
    <Page size="A4" style={styles.page}>
      {/* Filigrane */}
      <Text style={styles.watermark}>APPROUVÉ</Text>

      {/* En-tête */}
      <View style={styles.header}>
        <Text style={styles.title}>Attestation de Congé</Text>
        <Text style={styles.subtitle}>Système de Gestion des Ressources Humaines</Text>
      </View>

      {/* Corps */}
      <View style={styles.section}>
        <Row label="Employé"
          value={employee ? `${employee.prenom} ${employee.nom}` : '—'} />
        <Row label="Matricule"     value={employee?.matricule ?? '—'} />
        <Row label="Poste"         value={employee?.post ?? '—'} />
        <Row label="Type de congé"
          value={TYPE_LABELS[conge?.typeConge] || conge?.typeConge || '—'} />
        <Row label="Date de début"  value={fmtDate(conge?.dateDebut)} />
        <Row label="Date de fin"    value={fmtDate(conge?.dateFin)} />
        <Row label="Nombre de jours" value={String(conge?.nombreJours ?? '—')} />
        <Row label="Motif"          value={conge?.motif || '—'} />
        <Row label="Statut"         value="APPROUVÉ" />

        <Text style={styles.badge}>Congé approuvé par le Responsable RH</Text>
      </View>

      {/* Pied de page */}
      <View style={styles.footer}>
        <Text>Document généré automatiquement le {new Date().toLocaleDateString('fr-FR')}</Text>
        <Text>Ce document certifie l'approbation du congé par le service RH.</Text>
      </View>
    </Page>
  </Document>
);

export default CongePDF; 