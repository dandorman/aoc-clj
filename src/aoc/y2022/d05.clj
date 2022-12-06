(ns aoc.y2022.d05
  (:require
    [clojure.string :as str]))

(defn stack-crates [stacks line]
  (reduce (fn [stacks index]
            (let [crate (nth line index)]
              (if (not= crate \space)
                (update stacks (-> index dec (/ 4)) conj crate)
                stacks)))
          stacks
          (->> (range (count stacks))
               (map (comp inc (partial * 4)))
               (take-while #(< % (count line))))))

(defn build-stacks [lines]
  (let [lines (reverse (butlast lines))
        longest-line (apply max (map count lines))
        num-stacks (/ (inc longest-line) 4)
        stacks (into [] (repeat num-stacks []))]
    (reduce (fn [v line]
              (stack-crates v line))
            stacks
            lines)))

(defn parse-input [input]
  (let [lines (str/split-lines input)
        [stacks _ instructions] (partition-by empty? lines)]
    [(build-stacks stacks) instructions]))

(defn parse-instruction [instruction]
  (let [[_ & nums] (re-matches #"move (\d+) from (\d+) to (\d+)" instruction)
        [n src dst] (map #(Long/parseLong %) nums)]
    [n (dec src) (dec dst)]))

(defn process-instruction [f stacks instruction]
  (let [[n src dst] (parse-instruction instruction)]
    (f stacks n src dst)))

(defn process-instructions-with [f stacks instructions]
  (reduce (partial process-instruction f)
          stacks
          instructions))

;; part 1

(defn move-crate [stacks src dst]
  (let [crate (peek (nth stacks src))]
    (-> stacks
        (update src pop)
        (update dst conj crate))))

(defn move-single-crates [stacks n src dst]
  (->> stacks
       (iterate #(move-crate % src dst))
       (drop n)
       first))

(defn part [f]
  (let [process-instructions (partial process-instructions-with f)]
    (fn [input]
      (let [[stacks instructions] (parse-input input)
            stacks (process-instructions stacks instructions)]
        (apply str (keep peek stacks))))))

(def part-1 (part move-single-crates))

;; part 2

(defn move-multiple-crates [stacks n src dst]
  (let [[new-stack moving] (split-at (- (count (nth stacks src)) n) (nth stacks src))]
    (-> stacks
        (update dst into moving)
        (assoc src (vec new-stack)))))

(def part-2 (part move-multiple-crates))
