import React from 'react';
import { Card, Row, Col, Statistic, Button } from 'antd';
import { UserOutlined, CalendarOutlined, PlusOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';

const ReceptionistDashboard = () => {
  const navigate = useNavigate();

  return (
    <div>
      <h1>Receptionist Dashboard</h1>
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={8}>
          <Card>
            <Statistic
              title="Today's Appointments"
              value={0}
              prefix={<CalendarOutlined />}
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic
              title="Registered Patients"
              value={0}
              prefix={<UserOutlined />}
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Button type="primary" icon={<PlusOutlined />} block onClick={() => navigate('/receptionist/patients/register')}>
              Register Patient
            </Button>
          </Card>
        </Col>
      </Row>
      <Card title="Quick Actions">
        <Button type="primary" onClick={() => navigate('/receptionist/appointments/book')} style={{ marginRight: 8 }}>
          Book Appointment
        </Button>
        <Button onClick={() => navigate('/receptionist/patients')}>
          View Patients
        </Button>
      </Card>
    </div>
  );
};

export default ReceptionistDashboard;

