import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { useParams } from 'react-router-dom';
import { toast } from 'react-toastify';
import { Link } from 'react-router-dom';

const AddClinicals = () => {
  const [patient, setPatient] = useState(null);
  const [loading, setLoading] = useState(true);
  const [formData, setFormData] = useState({
    componentName: '',
    componentValue: '',
  });
  const [saving, setSaving] = useState(false);
  const { patientId } = useParams();

  useEffect(() => {
    const fetchPatientDetails = async () => {
      try {
        setLoading(true);
        const response = await axios.get(`http://localhost:8081/patientservices/patients/${patientId}`);
        setPatient(response.data);
      } catch (error) {
        console.error('Error fetching patient details:', error);
        setPatient(null);
      } finally {
        setLoading(false);
      }
    };

    if (patientId) {
      fetchPatientDetails();
    }
  }, [patientId]);

  const handleInputChange = (event) => {
    const { name, value } = event.target;
    setFormData((prevData) => ({
      ...prevData,
      [name]: value,
    }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    try {
      setSaving(true);
      await axios.post(`http://localhost:8081/patientservices/clinicaldata/clinicals`, {
        componentName: formData.componentName,
        componentValue: formData.componentValue,
        patientId: patientId
      });

      setFormData({ componentName: '', componentValue: '' });
      toast.success('Clinical data saved successfully!');
    } catch (error) {
      console.error('Error saving clinical data:', error);
      toast.error('Failed to save clinical data.');
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return <div>Loading patient details...</div>;
  }

  if (!patient) {
    return <div>No patient details found.</div>;
  }

  return (
    <div>
      <h1>Add Clinical Data</h1>
      {patient && (
        <>
          <p>First Name: {patient.firstName}</p>
          <p>Last Name: {patient.lastName}</p>
          <p>Age: {patient.age}</p>
        </>
      )}

      <form onSubmit={handleSubmit}>
        <div>
          <label htmlFor="componentName">Component Name:</label>
          <input
            type="text"
            id="componentName"
            name="componentName"
            value={formData.componentName}
            onChange={handleInputChange}
            required
          />
        </div>

        <div>
          <label htmlFor="componentValue">Component Value:</label>
          <input
            type="text"
            id="componentValue"
            name="componentValue"
            value={formData.componentValue}
            onChange={handleInputChange}
            required
          />
        </div>

        <button type="submit" disabled={saving}>
          {saving ? 'Saving...' : 'Save Clinical Data'}
        </button>
      </form>
      <Link to="/">Go Back</Link>
    </div>
  );
};

export default AddClinicals;
