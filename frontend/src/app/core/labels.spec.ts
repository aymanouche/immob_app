import { euros, quand, versChampDate, STATUT_OFFRE } from './labels';

describe('labels', () => {
  it('formate un prix en dirhams sans décimales', () => {
    expect(euros(1234).replace(/\s/g, '')).toBe('1234DH');
    expect(euros(null)).toBe('—');
  });

  it('affiche un tiret quand la date manque', () => {
    expect(quand(null)).toBe('—');
    expect(quand(undefined)).toBe('—');
  });

  it('prépare une valeur locale pour les champs date et datetime-local', () => {
    const date = new Date(2026, 0, 5, 9, 7);
    expect(versChampDate(date, true)).toBe('2026-01-05T09:07');
    expect(versChampDate(date, false)).toBe('2026-01-05');
  });

  it('traduit les statuts d’offre', () => {
    expect(STATUT_OFFRE['CONTRE_PROPOSITION']).toBe('Contre-proposition');
  });
});
