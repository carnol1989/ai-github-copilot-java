import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ReservationService } from '../../services/checkin';

@Component({
  imports: [FormsModule],
  selector: 'app-startcheckin',
  standalone: true,
  styleUrl: './startcheckin.css',
  templateUrl: './startcheckin.html',
})
export class Startcheckin {

  reservationId: number = 0;

  constructor(private service: ReservationService, private router: Router) {}

  onClick() {
    this.service.getReservationById(this.reservationId).subscribe(
      (data) => {
        console.log('Reservation data:', data);
        this.service.reservationData = data;
        this.router.navigate(['/checkIn']);
      }/*,
      (error) => {
        console.error('HTTP Status:', error.status);
        console.error('Error fetching reservation:', error);
      }*/
    );
  }

}
