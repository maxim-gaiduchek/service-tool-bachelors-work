import React, { PropsWithChildren } from 'react';

import { Form, FormProps } from 'antd';

import { FormItems, FormItemsProps } from 'components/forms';

export interface FormWrapperProps<T> extends PropsWithChildren<
    Omit<FormProps<T>, 'children'>
> {
    formItemsProps?: FormItemsProps;
}

interface FormWrapperComponent {
    <T>(props: FormWrapperProps<T>): React.ReactNode;

    useForm: typeof Form.useForm;
    useFormInstance: typeof Form.useFormInstance;
    useWatch: typeof Form.useWatch;
    Item: typeof Form.Item;
    List: typeof Form.List;
    ErrorList: typeof Form.ErrorList;
}

const FormWrapper = (<T,>({
    formItemsProps,
    children,
    ...formProps
}: FormWrapperProps<T>) => (
    <Form<T> {...formProps}>
        {formItemsProps && <FormItems {...formItemsProps} />}
        {children}
    </Form>
)) as FormWrapperComponent;

FormWrapper.useForm = Form.useForm;
FormWrapper.useFormInstance = Form.useFormInstance;
FormWrapper.useWatch = Form.useWatch;
FormWrapper.Item = Form.Item;
FormWrapper.List = Form.List;
FormWrapper.ErrorList = Form.ErrorList;

export { FormWrapper as Form };
export { type FormWrapperProps as FormProps };

export { type NamePath } from 'antd/es/form/interface';
