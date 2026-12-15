import { SectionTitle } from '../components/layout/Ornaments';

const FAQ = [
  { q: 'Where is my order?', a: 'Keep your confirmation number (it starts with CL-). Send it to support and we will look up your order.' },
  { q: 'What do the condition grades mean?', a: 'New: unused. Like New: used briefly, no visible wear. Good: used, works perfectly, light wear. Fair: visible wear but fully usable.' },
  { q: 'Someone bought the last item before me. What happened?', a: 'Stock is checked again when you place an order. If an item sold out, nothing is charged and you can update your bag.' },
  { q: 'Is my card stored?', a: 'No. Payment on CampusLoop is simulated for this project, and card details are never stored.' },
];

export default function ContactPage() {
  return (
    <div className="container">
      <div className="page-head prose">
        <p className="eyebrow">Contact &amp; support</p>
        <h1>We are here to help.</h1>
        <p>Questions about an order, a listing or your account? Reach the CampusLoop support team.</p>
      </div>

      <div className="contact-grid">
        <article>
          <h3>Email</h3>
          <p><a href="mailto:support@campusloop.example">support@campusloop.example</a></p>
          <p className="muted">We reply within one business day.</p>
        </article>
        <article>
          <h3>Phone</h3>
          <p><a href="tel:+16145550142">(614) 555-0142</a></p>
          <p className="muted">Monday to Friday, 9 am to 6 pm ET.</p>
        </article>
        <article>
          <h3>Campus help desk</h3>
          <p>Student Union, Room 214</p>
          <p className="muted">Drop in during finals and move-out weeks.</p>
        </article>
      </div>

      <SectionTitle eyebrow="FAQ" title="Common questions" />
      <div className="faq prose" style={{ margin: '0 auto' }}>
        {FAQ.map((item) => (
          <details key={item.q}>
            <summary>{item.q}</summary>
            <p>{item.a}</p>
          </details>
        ))}
      </div>
      <p className="muted" style={{ textAlign: 'center', marginTop: 'var(--space-5)' }}>
        Contact details are fictional (reserved example domain and 555 number) for this course project.
      </p>
    </div>
  );
}
