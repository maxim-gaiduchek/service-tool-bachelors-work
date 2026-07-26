import React, { useCallback, useEffect, useState } from 'react';

import { FormInstance, Modal } from 'antd';

import { Form, FormItems, FormProps } from 'components/forms';
import { ModalProps, UseModalHook } from 'components/modal';

export interface FormModalFormProps<Values> extends Omit<
    FormProps<Values>,
    'onFinish'
> {
    onFinish?: (values: Values) => Promise<void> | void;
}

export interface UseFormModalProps<Values> {
    formProps?: FormModalFormProps<Values>;
    modalProps?: ModalProps;
    defaultValue?: Partial<Values>;
}

export interface UseFormModalHook<Values> extends UseModalHook {
    form: FormInstance<Values>;
    submit: () => void;
    reset: () => void;
    clear: () => void;
}

export const useFormModal = <Values,>({
    formProps: defaultFormProps = {},
    modalProps: defaultModalProps = {},
    defaultValue,
}: UseFormModalProps<Values> = {}): UseFormModalHook<Values> => {
    const {
        formItemsProps,
        form: defaultForm,
        onFinish: defaultOnFinish,
        ...formProps
    } = defaultFormProps;
    const { children, onCancel, ...modalProps } = defaultModalProps;

    const [form] = Form.useForm<Values>(defaultForm);
    const [open, setOpen] = useState(false);
    const [loading, setLoading] = useState(false);

    const show = () => {
        setOpen(true);
    };

    const hide = () => {
        setOpen(false);
    };

    const toggle = () => {
        setOpen((prev) => !prev);
    };

    const reset = () => {
        form.resetFields();
        if (defaultValue) {
            form.setFieldsValue(defaultValue);
        }
    };

    const clear = () => {
        form.resetFields();
        form.setFieldsValue({} as Partial<Values>);
    };

    const submit = () => {
        form.submit();
    };

    const onFinish: FormProps<Values>['onFinish'] = async (values: Values) => {
        setLoading(true);
        try {
            await defaultOnFinish?.(values);
            hide();
        } finally {
            setLoading(false);
        }
    };

    const renderForm = useCallback(
        (dom: React.ReactNode) => (
            <Form<Values> form={form} onFinish={onFinish} {...formProps}>
                {dom}
            </Form>
        ),
        [form, formProps],
    );

    const modal = (
        <Modal
            {...modalProps}
            modalRender={renderForm}
            open={open}
            okButtonProps={{
                ...modalProps?.okButtonProps,
                autoFocus: true,
                htmlType: 'submit',
            }}
            confirmLoading={loading}
            onCancel={(e) => {
                hide();
                onCancel?.(e);
            }}
            styles={{
                body: {
                    paddingTop: 10,
                    ...(typeof modalProps.styles === 'object'
                        ? modalProps.styles.body
                        : {}),
                },
            }}
        >
            {formItemsProps && <FormItems {...formItemsProps} />}
            {children}
        </Modal>
    );

    useEffect(() => {
        if (open) {
            reset();
        }
    }, [open]);

    return {
        open,
        show,
        hide,
        toggle,
        setOpen,
        onOk: modalProps.onOk,
        modal,
        form,
        submit,
        reset,
        clear,
    };
};
