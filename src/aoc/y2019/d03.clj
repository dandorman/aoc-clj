(ns aoc.y2019.d03
  (:require
    [clojure.string :as str]))

(defn parse-direction [direction]
  (let [[_ dir dist] (re-find #"([URDL])(\d+)" direction)
        dir (first dir)
        dist (Long/parseLong dist)]
    [dir dist]))

(defn parse-wire [wire]
  (let [directions (str/split wire #",")
        directions (mapv parse-direction directions)]
    (:lines (reduce (fn [{:keys [x y] :as state} [dir dist]]
                      (case dir
                        \U (-> state
                               (update :y + dist)
                               (update :lines conj {:type :vertical
                                                    :dir :up
                                                    :length dist
                                                    :x x
                                                    :y1 y
                                                    :y2 (+ y dist)}))
                        \R (-> state
                               (update :x + dist)
                               (update :lines conj {:type :horizontal
                                                    :dir :right
                                                    :length dist
                                                    :x1 x
                                                    :x2 (+ x dist)
                                                    :y y}))
                        \D (-> state
                               (update :y - dist)
                               (update :lines conj {:type :vertical
                                                    :dir :down
                                                    :length dist
                                                    :x x
                                                    :y1 (- y dist)
                                                    :y2 y}))
                        \L (-> state
                               (update :x - dist)
                               (update :lines conj {:type :horizontal
                                                    :dir :left
                                                    :length dist
                                                    :x1 (- x dist)
                                                    :x2 x
                                                    :y y}))))
                    {:x 0 :y 0 :lines []}
                    directions))))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv parse-wire)))

(defn intersection [line wire]
  (some (fn [line']
          (when (not= (:type line) (:type line'))
            (case (:type line)
              :horizontal
              (when (and (< (:y1 line') (:y line) (:y2 line'))
                         (< (:x1 line) (:x line') (:x2 line)))
                {:x (:x line') :y (:y line)})

              :vertical
              (when (and (< (:x1 line') (:x line) (:x2 line'))
                         (< (:y1 line) (:y line') (:y2 line)))
                {:x (:x line) :y (:y line')}))))
        wire))

(defn intersections [wire1 wire2]
  (keep #(intersection % wire2) wire1))

(defn dist [{x1 :x y1 :y} {x2 :x y2 :y}]
  (+ (abs (- x2 x1))
     (abs (- y2 y1))))

(defn part-1 [input]
  (let [[wire1 wire2] (parse-input input)]
    (->> (intersections wire1 wire2)
         (map (partial dist {:x 0 :y 0}))
         sort
         first)))

(defn intersection-with-steps [steps-so-far line wire]
  (some (fn [line']
          (when (not= (:type line) (:type line'))
            (case (:type line)
              :horizontal
              (when (and (< (:y1 line') (:y line) (:y2 line'))
                         (< (:x1 line) (:x line') (:x2 line)))
                {:x (:x line')
                 :y (:y line)
                 :steps (+ steps-so-far
                           (if (= (:dir line) :left)
                             (- (:x2 line) (:x line'))
                             (- (:x line') (:x1 line))))})

              :vertical
              (when (and (< (:x1 line') (:x line) (:x2 line'))
                         (< (:y1 line) (:y line') (:y2 line)))
                {:x (:x line)
                 :y (:y line')
                 :steps (+ steps-so-far
                           (if (= (:dir line) :up)
                             (- (:y line') (:y1 line))
                             (- (:y2 line) (:y line'))))}))))
        wire))

(defn intersections-with-steps [wire1 wire2]
  (:intersections (reduce (fn [state line]
                            (let [state' (update state :steps + (:length line))]
                              (if-let [ix (intersection-with-steps (:steps state) line wire2)]
                                (update state' :intersections assoc {:x (:x ix) :y (:y ix)} (:steps ix))
                                state')))
                          {:steps 0 :intersections {}}
                          wire1)))

(defn part-2 [input]
  (let [[wire1 wire2] (parse-input input)
        ixs1 (intersections-with-steps wire1 wire2)
        ixs2 (intersections-with-steps wire2 wire1)]
    (-> (merge-with + ixs1 ixs2)
        vals
        sort
        first)))
