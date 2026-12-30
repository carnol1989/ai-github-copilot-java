import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ReservationService } from '../../services/checkin';
import { Router } from '@angular/router';

@Component({
  imports: [FormsModule],
  selector: 'app-checkin',
  styleUrl: './checkin.css',
  templateUrl: './checkin.html',
})
export class Checkin {

  noOfbags: number = 0;
  data: any;

  constructor(private service: ReservationService, private router: Router) {}

  ngOnInit() {
    this.data = this.service.reservationData;
  }

  checkIn() {
    let request = {
      id: this.data.id,
      checkedIn: true,
      numberOfBags: this.noOfbags,
    };

    this.service.updateReservation(request).subscribe(
      (data) => {
        console.log('Reservation updated:', data);
        this.router.navigate(['/confirm']);
      }/*,
      (error) => {
        console.error('HTTP Status:', error.status);
        console.error('Error updating reservation:', error);
      }*/
    );  
  }

}
