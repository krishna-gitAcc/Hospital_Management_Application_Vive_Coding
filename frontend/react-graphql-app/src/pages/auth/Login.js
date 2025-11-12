import React, { useState } from 'react';
import { Form, Input, Button, Card, Select, message } from 'antd';
import { UserOutlined, LockOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

const Login = () => {
  const [loading, setLoading] = useState(false);
  const [authType, setAuthType] = useState('jwt');
  const navigate = useNavigate();
  const { login } = useAuth();

  const onFinish = async (values) => {
    setLoading(true);
    try {
      await login(values.email, values.password, authType);
      message.success('Login successful!');
      const user = JSON.parse(localStorage.getItem('user'));
      const basePath = user?.role === 'PATIENT' ? '/patient' :
                      user?.role === 'DOCTOR' ? '/doctor' :
                      user?.role === 'ADMIN' ? '/admin' :
                      user?.role === 'RECEPTIONIST' ? '/receptionist' : '/patient';
      navigate(`${basePath}/dashboard`);
    } catch (error) {
      message.error('Login failed: ' + (error.response?.data?.message || error.message));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh', background: '#f0f2f5' }}>
      <Card style={{ width: 400 }}>
        <h2 style={{ textAlign: 'center', marginBottom: 24 }}>Hospital Management System</h2>
        <Form
          name="login"
          onFinish={onFinish}
          layout="vertical"
        >
          <Form.Item label="Authentication Type">
            <Select value={authType} onChange={setAuthType}>
              <Select.Option value="jwt">JWT</Select.Option>
              <Select.Option value="session">Session-based</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="email"
            rules={[{ required: true, message: 'Please input your email!' }]}
          >
            <Input prefix={<UserOutlined />} placeholder="Email" />
          </Form.Item>
          <Form.Item
            name="password"
            rules={[{ required: true, message: 'Please input your password!' }]}
          >
            <Input.Password prefix={<LockOutlined />} placeholder="Password" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" block loading={loading}>
              Login
            </Button>
          </Form.Item>
          <div style={{ textAlign: 'center' }}>
            <a href="/register">Register new account</a>
          </div>
        </Form>
      </Card>
    </div>
  );
};

export default Login;

