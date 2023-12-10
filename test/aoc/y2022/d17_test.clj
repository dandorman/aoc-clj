(ns aoc.y2022.d17-test
  (:require [aoc.util :as u]
            [aoc.y2022.d17 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 17 "example"))

(def input (u/input 2022 17))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 3068
                      input 3227))

#_(deftest part-2-test
    (are [input output] (= output (part-2 input))
                        example-input 0
                        input 0))
