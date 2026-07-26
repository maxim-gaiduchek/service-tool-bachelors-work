export const unitDocumentKeysFactory = {
    unitDocuments: (unitId: number | undefined) =>
        ['unit', unitId, 'documents'] as const,
};
