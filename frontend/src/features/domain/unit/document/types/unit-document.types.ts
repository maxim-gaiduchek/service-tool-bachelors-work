export const UNIT_DOCUMENT_TYPES = ['DOCUMENT', 'LINK'] as const;

export type UnitDocumentType = (typeof UNIT_DOCUMENT_TYPES)[number];
