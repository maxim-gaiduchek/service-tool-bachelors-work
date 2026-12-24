export type MessageTextPart =
    | { type: 'text'; value: string }
    | { type: 'link'; value: string; href: string };

const LINK_PATTERN = /https:\/\/[^\s<>"']+/gi;
const TRAILING_PUNCTUATION_PATTERN = /[.,;:!?…»”’)\]}]+$/;

const countChar = (value: string, char: string) => value.split(char).length - 1;

const trimLinkEnd = (link: string) => {
    let trimmed = link;
    let match = trimmed.match(TRAILING_PUNCTUATION_PATTERN);
    while (match) {
        const tail = match[0];
        const keepParenthesis =
            tail.startsWith(')') &&
            countChar(trimmed, '(') >= countChar(trimmed, ')');
        if (keepParenthesis) {
            break;
        }
        trimmed = trimmed.slice(0, -1);
        match = trimmed.match(TRAILING_PUNCTUATION_PATTERN);
    }
    return trimmed;
};

const toHttpsHref = (link: string) => {
    try {
        const url = new URL(link);
        return url.protocol === 'https:' && url.hostname ? url.href : undefined;
    } catch {
        return undefined;
    }
};

export const splitMessageTextByLinks = (text: string): MessageTextPart[] => {
    const parts: MessageTextPart[] = [];
    let textStart = 0;
    Array.from(text.matchAll(LINK_PATTERN)).forEach((match) => {
        const start = match.index ?? 0;
        const link = trimLinkEnd(match[0]);
        const href = toHttpsHref(link);
        if (!href) {
            return;
        }
        if (start > textStart) {
            parts.push({ type: 'text', value: text.slice(textStart, start) });
        }
        parts.push({ type: 'link', value: link, href });
        textStart = start + link.length;
    });
    if (textStart < text.length) {
        parts.push({ type: 'text', value: text.slice(textStart) });
    }
    return parts;
};
