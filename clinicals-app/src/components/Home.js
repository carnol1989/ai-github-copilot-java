import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';
import { toast } from 'react-toastify';

const Home = () => {
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const deletePatient = async (id) => {
    try {
      await axios.delete(`http://localhost:8081/patientservices/patients/${id}`);
      toast.success('Patient deleted successfully');
      setPatients((prevPatients) => prevPatients.filter((patient) => patient.id !== id));
    } catch (err) {
      toast.error('Failed to delete patient');
      console.error('Error deleting patient:', err);
      setError('Failed to delete patient.');
    }
  };

  useEffect(() => {
    const fetchPatients = async () => {
      try {
        const response = await axios.get('http://localhost:8081/patientservices/patients');
        setPatients(response.data);
      } catch (err) {
        setError('Failed to fetch patient details.');
      } finally {
        setLoading(false);
      }
    };

    fetchPatients();
  }, []);

  if (loading) {
    return <p>Loading patient details...</p>;
  }

  if (error) {
    return <p>{error}</p>;
  }

  return (
    <div>
      <h2>Patient Details</h2>
      <table align="center">
        <thead>
          <tr>
            <th>First Name</th>
            <th>Last Name</th>
            <th>Age</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {patients.map((patient) => (
            <tr key={patient.id}>
              <td>{patient.firstName || 'N/A'}</td>
              <td>{patient.lastName || 'N/A'}</td>
              <td>{patient.age || 'N/A'}</td>
              <td>
                <Link to={`/addClinicals/${patient.id}`}>Add Clinical Data</Link>
              </td>
              <td>
                <button type="button" onClick={() => deletePatient(patient.id)}>
                  Delete Patient
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <Link to="/addPatient">Add New Patient</Link>
    </div>
  );
};

export default Home;
