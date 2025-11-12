import React from 'react';
import { Card, Row, Col, Statistic } from 'antd';
import { UserOutlined, MedicineBoxOutlined, CalendarOutlined, DollarOutlined } from '@ant-design/icons';

const AdminDashboard = () => {
  return (
    <div>
      <h1>Admin Dashboard</h1>
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card>
            <Statistic
              title="Total Users"
              value={0}
              prefix={<UserOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="Doctors"
              value={0}
              prefix={<MedicineBoxOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="Appointments"
              value={0}
              prefix={<CalendarOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="Revenue"
              value={0}
              prefix={<DollarOutlined />}
              precision={2}
            />
          </Card>
        </Col>
      </Row>
      <Card title="System Overview">
        <p>Manage users, doctors, appointments, and invoices from this dashboard.</p>
      </Card>
    </div>
  );
};

export default AdminDashboard;

