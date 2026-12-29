import { AfterContentChecked, AfterContentInit, AfterViewChecked, AfterViewInit, Component, DoCheck, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild, ElementRef } from '@angular/core';
import { Student } from '../../models/student';

@Component({
  selector: 'app-lifecycle-demo',
  standalone: true,
  templateUrl: './lifecycle-demo.html',
  styleUrl: './lifecycle-demo.css',
})
export class LifecycleDemoComponent implements OnChanges, OnInit, DoCheck, AfterContentInit, AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy {
  @Input({ required: true }) student!: Student;
  @ViewChild('viewMarker') viewMarker?: ElementRef<HTMLParagraphElement>;

  private timerId: ReturnType<typeof setInterval> | undefined;
  viewReady = false;

  ngOnChanges(changes: SimpleChanges): void {
    console.log('[Lifecycle] ngOnChanges', changes);
  }

  ngOnInit(): void {
    console.log('[Lifecycle] ngOnInit');
    this.timerId = setInterval(() => console.log('[Lifecycle] cleanup timer is active'), 30000);
  }

  ngDoCheck(): void {
    console.log('[Lifecycle] ngDoCheck');
  }

  ngAfterContentInit(): void {
    console.log('[Lifecycle] ngAfterContentInit');
  }

  ngAfterContentChecked(): void {
    console.log('[Lifecycle] ngAfterContentChecked');
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    console.log('[Lifecycle] ngAfterViewInit - ViewChild:', this.viewMarker?.nativeElement.textContent);
  }

  ngAfterViewChecked(): void {
    console.log('[Lifecycle] ngAfterViewChecked');
  }

  ngOnDestroy(): void {
    if (this.timerId) {
      clearInterval(this.timerId);
    }
    console.log('[Lifecycle] ngOnDestroy - timer cleared');
  }
}
