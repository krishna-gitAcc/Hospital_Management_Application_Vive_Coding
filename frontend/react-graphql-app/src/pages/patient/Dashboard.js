import React from 'react';
import { Card, Row, Col, Statistic, Button } from 'antd';
import { CalendarOutlined, DollarOutlined, UserOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import AppointmentList from '../../components/patient/AppointmentList';

const PatientDashboard = () => {
  const navigate = useNavigate();

  return (
    <div>
      <h1>Patient Dashboard</h1>
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={8}>
          <Card>
            <Statistic
              title="Upcoming Appointments"
              value={0}
              prefix={<CalendarOutlined />}
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic
              title="Pending Invoices"
              value={0}
              prefix={<DollarOutlined />}
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic
              title="Profile"
              value="Complete"
              prefix={<UserOutlined />}
            />
          </Card>
        </Col>
      </Row>
      <Card
        title="My Appointments"
        extra={<Button type="primary" onClick={() => navigate('/patient/appointments/book')}>Book Appointment</Button>}
      >
        <AppointmentList />
      </Card>
    </div>
  );
};

export default PatientDashboard;

