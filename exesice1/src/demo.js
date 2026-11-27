 

const { SocialGraph } = require('./SocialGraph');

// Small social network used in the report
const names = ['Alice', 'Bob', 'Chloe', 'David', 'Emma', 'Farid'];
const g = new SocialGraph(names.length);

[[0, 1], [0, 2], [1, 2], [1, 3], [3, 4]].forEach(([u, v]) => g.add_friendship(u, v));
// Farid (5) has no friends -> isolated user

const label = (ids) => ids.map((id) => names[id]).join(', ') || '(none)';

console.log('=== LAB 6 - Exercise 1: Social graph ===');
console.log('Users:', g.get_num_users(), '| Friendships:', g.get_num_edges());
names.forEach((name, u) => {
  console.log(`  ${name.padEnd(6)} degree=${g.get_degree(u)}  friends: ${label(g.get_friends(u))}`);
});
console.log('Alice & Bob friends?  ', g.are_friends(0, 1, 'matrix'), '(matrix)', g.are_friends(0, 1, 'list'), '(list)');
console.log('Alice & Emma friends? ', g.are_friends(0, 4, 'matrix'), '(matrix)', g.are_friends(0, 4, 'list'), '(list)');
console.log('Complete graph?', g.is_complete_graph());
console.log('Density:', g.graph_density().toFixed(4));
console.log('Degree distribution:', g.degree_distribution());

g.remove_friendship(1, 3);
console.log('\nAfter removing Bob-David: friendships =', g.get_num_edges(),
  '| Bob friends:', label(g.get_friends(1)));

const m = g.list_to_matrix();
console.log('\nAdjacency matrix rebuilt from the lists:');
m.matrix.forEach((row, i) => console.log(`  ${names[i].padEnd(6)} ${row.join(' ')}`));
