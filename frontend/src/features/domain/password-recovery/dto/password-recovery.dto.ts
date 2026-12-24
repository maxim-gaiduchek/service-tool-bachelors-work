export interface PasswordRecoveryInfoParams {
    token: string;
}

export interface PasswordRecoveryInfoDto {
    valid: boolean;
}

export interface PasswordRecoveryRequestDto {
    email: string;
}

export interface PasswordRecoveryPasswordDto {
    token: string;
    password: string;
}
