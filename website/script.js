// Smooth reveal animations
const observer = new IntersectionObserver(
  (entries) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        entry.target.classList.add("visible");
        observer.unobserve(entry.target);
      }
    });
  },
  { threshold: 0.12 }
);

document.querySelectorAll(".reveal").forEach((el) => observer.observe(el));

// Interactive accent theme preview switcher
const buttons = document.querySelectorAll("[data-set-accent]");
buttons.forEach((btn) => {
  btn.addEventListener("click", () => {
    const accent = btn.getAttribute("data-set-accent");
    document.body.setAttribute("data-accent", accent);
    buttons.forEach((b) => b.classList.remove("active"));
    btn.classList.add("active");
  });
});
