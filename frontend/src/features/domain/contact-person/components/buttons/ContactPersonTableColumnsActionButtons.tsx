import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import {
    ContactPersonDto,
    useContactPersonUpdateModal,
} from 'features/domain/contact-person';
import { USER_MANAGEMENT_ROLES } from 'features/domain/user';

interface ContactPersonTableColumnsActionButtonsProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonTableColumnsActionButtons: React.FC<
    ContactPersonTableColumnsActionButtonsProps
> = ({ contactPerson }) => {
    const {
        modal: contactPersonUpdateModal,
        show: showContactPersonUpdateModal,
    } = useContactPersonUpdateModal({ contactPerson });

    return (
        <TableActions>
            <GuardedButton
                hint="edit"
                roles={USER_MANAGEMENT_ROLES}
                icon={<EditOutlined />}
                onClick={showContactPersonUpdateModal}
                disabled={contactPerson.deleted}
            />
            {contactPersonUpdateModal}
        </TableActions>
    );
};
