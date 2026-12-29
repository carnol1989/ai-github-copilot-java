import React, { useState } from 'react';
import axios from 'axios';
import { toast } from 'react-toastify';
import { Link } from 'react-router-dom';

const AddClinicals = () => {
  const [patient, setPatient] = useState({
    firstName: '',
    lastName: '',
    age: ''
  });

  const handleChange = (event) => {
    const { name, value } = event.target;
    setPatient((prevPatient) => ({
      ...prevPatient,
      [name]: value
    }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    try {
      const response = await axios.post('http://localhost:8081/patientservices/patients', {
        firstName: patient.firstName,
        lastName: patient.lastName,
        age: Number(patient.age)
      });

      toast.success('Patient saved successfully');
      console.log('Patient saved:', response.data);
      setPatient({ firstName: '', lastName: '', age: '' });
    } catch (error) {
      toast.error('Failed to save patient');
      console.error('Error saving patient:', error);
    }
  };

  return (
    <div>
      <h1>Add Patient</h1>
      <form onSubmit={handleSubmit}>
        <div>
          <label htmlFor="firstName">First Name:</label>
          <input
            type="text"
            id="firstName"
            name="firstName"
            value={patient.firstName}
            onChange={handleChange}
            required
          />
        </div>

        <div>
          <label htmlFor="lastName">Last Name:</label>
          <input
            type="text"
            id="lastName"
            name="lastName"
            value={patient.lastName}
            onChange={handleChange}
            required
          />
        </div>

        <div>
          <label htmlFor="age">Age:</label>
          <input
            type="number"
            id="age"
            name="age"
            value={patient.age}
            onChange={handleChange}
            min="0"
            required
          />
        </div>

        <button type="submit">Save Patient</button>
      </form>
      <Link to="/">Go Back</Link>
    </div>
  );
};

export default AddClinicals;
