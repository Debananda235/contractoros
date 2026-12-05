import { createTheme } from '@mui/material/styles';

const theme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: '#216451',
      light: '#478371',
      dark: '#174638',
    },
    secondary: {
      main: '#9b561b',
    },
    background: {
      default: '#f3f6f4',
      paper: '#ffffff',
    },
    text: { primary: '#192e28', secondary: '#536760' },
    divider: '#dce6e1',
  },
  typography: {
    fontFamily: '"Inter", "Roboto", "Helvetica", "Arial", sans-serif',
    h4: { fontWeight: 750, letterSpacing: '-0.035em', fontSize: 'clamp(1.65rem, 4vw, 2.125rem)' },
    h5: { fontWeight: 600 },
    h6: { fontWeight: 600 },
  },
  shape: {
    borderRadius: 12,
  },
  components: {
    MuiButton: {
      styleOverrides: {
        root: {
          textTransform: 'none',
          fontWeight: 600,
        },
        contained: { boxShadow: 'none', '&:hover': { boxShadow: 'none' } },
      },
    },
    MuiCard: {
      styleOverrides: {
        root: {
          border: '1px solid #dce6e1',
          boxShadow: '0 2px 6px rgba(25,46,40,0.04)',
        },
      },
    },
    MuiTableCell: {
      styleOverrides: {
        head: { backgroundColor: '#edf3ef', fontWeight: 700, color: '#385149' },
      },
    },
  },
});

export default theme;
