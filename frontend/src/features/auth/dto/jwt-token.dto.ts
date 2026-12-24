import { TokenType } from 'features/auth';

export interface JwtTokensDto {
    accessToken: string;
    type: TokenType;
    userId: number;
}
