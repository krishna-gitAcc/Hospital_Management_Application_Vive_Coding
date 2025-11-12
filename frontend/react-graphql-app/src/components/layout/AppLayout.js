import React from 'react';
import { Layout, Menu, Avatar, Dropdown, Space } from 'antd';
import { useNavigate, useLocation } from 'react-router-dom';
import {
  UserOutlined,
  MedicineBoxOutlined,
  CalendarOutlined,
  DollarOutlined,
  LogoutOutlined,
  DashboardOutlined,
} from '@ant-design/icons';
import { useAuth } from '../../context/AuthContext';

const { Header, Sider } = Layout;

const AppLayout = ({ children }) => {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, logout } = useAuth();

  const getMenuItems = () => {
    const baseItems = [
      {
        key: '/dashboard',
        icon: <DashboardOutlined />,
        label: 'Dashboard',
      },
    ];

    switch (user?.role) {
      case 'PATIENT':
        return [
          ...baseItems,
          {
            key: '/patient/appointments',
            icon: <CalendarOutlined />,
            label: 'My Appointments',
          },
          {
            key: '/patient/invoices',
            icon: <DollarOutlined />,
            label: 'Invoices',
          },
        ];
      case 'DOCTOR':
        return [
          ...baseItems,
          {
            key: '/doctor/appointments',
            icon: <CalendarOutlined />,
            label: 'Appointments',
          },
          {
            key: '/doctor/schedule',
            icon: <CalendarOutlined />,
            label: 'Schedule',
          },
        ];
      case 'ADMIN':
        return [
          ...baseItems,
          {
            key: '/admin/users',
            icon: <UserOutlined />,
            label: 'Users',
          },
          {
            key: '/admin/doctors',
            icon: <MedicineBoxOutlined />,
            label: 'Doctors',
          },
          {
            key: '/admin/appointments',
            icon: <CalendarOutlined />,
            label: 'Appointments',
          },
          {
            key: '/admin/invoices',
            icon: <DollarOutlined />,
            label: 'Invoices',
          },
        ];
      case 'RECEPTIONIST':
        return [
          ...baseItems,
          {
            key: '/receptionist/patients',
            icon: <UserOutlined />,
            label: 'Patients',
          },
          {
            key: '/receptionist/appointments',
            icon: <CalendarOutlined />,
            label: 'Appointments',
          },
        ];
      default:
        return baseItems;
    }
  };

  const userMenuItems = [
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: 'Logout',
      onClick: () => {
        logout();
        navigate('/login');
      },
    },
  ];

  const getBasePath = () => {
    if (user?.role === 'PATIENT') return '/patient';
    if (user?.role === 'DOCTOR') return '/doctor';
    if (user?.role === 'ADMIN') return '/admin';
    if (user?.role === 'RECEPTIONIST') return '/receptionist';
    return '';
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider collapsible>
        <div style={{ color: 'white', padding: '16px', textAlign: 'center', fontWeight: 'bold' }}>
          Hospital MS
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={getMenuItems()}
          onClick={({ key }) => navigate(`${getBasePath()}${key}`)}
        />
      </Sider>
      <Layout>
        <Header style={{ background: '#fff', padding: '0 24px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h2>Hospital Management System</h2>
          <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
            <Space style={{ cursor: 'pointer' }}>
              <Avatar icon={<UserOutlined />} />
              <span>{user?.email}</span>
            </Space>
          </Dropdown>
        </Header>
        {children}
      </Layout>
    </Layout>
  );
};

export default AppLayout;

