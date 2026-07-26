import { TokenType } from 'features/auth';

export interface JwtTokensDto {
    accessToken: string;
    refreshToken: string;
    type: TokenType;
    userId: number;
}
