export const joinClassNames = (
    ...classNames: (string | false | null | undefined)[]
) => classNames.filter(Boolean).join(' ');
