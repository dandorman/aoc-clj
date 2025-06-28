(ns aoc.y2023.d18
  (:require
   [clojure.string :as str]))

(defn parse-input [input]
  (let [parse-line (fn [line]
                     (let [[dir dist color] (str/split line #" ")]
                       {:dir (keyword dir)
                        :dist (parse-long dist)
                        :color (subs color 2 8)}))]
    (->> input
         str/split-lines
         (remove str/blank?)
         (mapv parse-line))))

(defn trace-vertices [instructions dir->delta]
  (loop [pos [0 0]
         vertices [[0 0]]
         remaining instructions]
    (if (empty? remaining)
      vertices
      (let [{:keys [dir dist]} (first remaining)
            [dr dc] (dir->delta dir)
            new-pos [(+ (first pos) (* dr dist))
                     (+ (second pos) (* dc dist))]]
        (recur new-pos
               (conj vertices new-pos)
               (rest remaining))))))

(defn shoelace-area [vertices]
  (let [n (count vertices)]
    (/ (abs (reduce +
                    (for [i (range n)]
                      (let [[x1 y1] (nth vertices i)
                            [x2 y2] (nth vertices (mod (inc i) n))]
                        (- (* x1 y2) (* x2 y1))))))
       2)))

(defn part-1 [input]
  (let [dir->delta {:U [-1 0] :D [1 0] :L [0 -1] :R [0 1]}
        instructions (parse-input input)
        vertices (trace-vertices instructions dir->delta)
        area (shoelace-area vertices)
        perimeter (reduce + (map :dist instructions))]
    (+ area (/ perimeter 2) 1)))

(defn part-2 [input]
  (let [dir->delta {0 [0 1] 1 [1 0] 2 [0 -1] 3 [-1 0]}
        instructions (for [{:keys [color]} (parse-input input)]
                       (let [dist-hex (subs color 0 5)
                             dir-code (parse-long (subs color 5 6))]
                         {:dir dir-code
                          :dist (Long/parseLong dist-hex 16)}))
        vertices (trace-vertices instructions dir->delta)
        area (shoelace-area vertices)
        perimeter (reduce + (map :dist instructions))]
    (+ area (/ perimeter 2) 1)))
