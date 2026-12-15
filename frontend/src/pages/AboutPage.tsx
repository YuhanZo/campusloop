import { SectionTitle } from '../components/layout/Ornaments';

/** Fictional leadership: these people do not exist. */
const TEAM = [
  { name: 'Avery Chen', role: 'Co-founder & CEO', bio: 'Sold a whole dorm room of furniture in move-out week and decided there had to be a better way.' },
  { name: 'Marcus Bell', role: 'Co-founder & CTO', bio: 'Builds the systems that keep stock honest, so two students never buy the same last item.' },
  { name: 'Lina Okafor', role: 'Head of Community', bio: 'Runs campus ambassador programs and listens to what students actually want to trade.' },
  { name: 'Sam Rivera', role: 'Head of Trust & Safety', bio: 'Sets the condition grades and keeps CampusLoop a place where peers can trust each other.' },
];

function initials(name: string): string {
  return name.split(' ').map((p) => p[0]).join('');
}

export default function AboutPage() {
  return (
    <div className="container">
      <div className="page-head prose">
        <p className="eyebrow">About us</p>
        <h1>Good things deserve another loop.</h1>
        <p>
          Every semester, students throw away textbooks, mini fridges and gaming gear that someone two dorms away would
          love to have. CampusLoop connects them: a marketplace only for students, built around what students care about.
        </p>
      </div>

      <SectionTitle eyebrow="Our mission" title="Affordable, sustainable, student-to-student" />
      <p className="prose" style={{ margin: '0 auto var(--space-5)', textAlign: 'center' }}>
        Make campus life cheaper and less wasteful by keeping useful things in circulation among people who share a
        campus, a schedule and often the same interests.
      </p>

      <SectionTitle eyebrow="Our strategy" title="How we compete" />
      <div className="values">
        <article>
          <h3>Peers, not strangers</h3>
          <p>Every seller is a student, so buyers trade with people like them. Seller profiles show major and class year.</p>
        </article>
        <article>
          <h3>Honest condition grades</h3>
          <p>Four clear grades (New, Like New, Good, Fair) and live stock levels, so what you see is what you get.</p>
        </article>
        <article>
          <h3>Built for campus culture</h3>
          <p>Categories follow what students really buy: textbooks, dorm living, gaming, sneakers, fandom merch and music.</p>
        </article>
      </div>

      <SectionTitle eyebrow="Leadership" title="The team behind the loop">
        <p className="muted">Fictional profiles for this course project.</p>
      </SectionTitle>
      <ul className="team">
        {TEAM.map((person) => (
          <li key={person.name}>
            <article>
              <span className="avatar" aria-hidden="true">{initials(person.name)}</span>
              <h3>{person.name}</h3>
              <p className="role">{person.role}</p>
              <p>{person.bio}</p>
            </article>
          </li>
        ))}
      </ul>
    </div>
  );
}
